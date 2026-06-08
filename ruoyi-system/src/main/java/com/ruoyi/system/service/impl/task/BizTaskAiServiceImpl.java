package com.ruoyi.system.service.impl.task;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.task.BizTask;
import com.ruoyi.system.service.task.IBizTaskAiService;

/**
 * AI 辅助生成任务（豆包AI + 规则降级）
 *
 * @author ruoyi
 */
@Service
public class BizTaskAiServiceImpl implements IBizTaskAiService
{
    private static final Logger log = LoggerFactory.getLogger(BizTaskAiServiceImpl.class);

    @Value("${doubao.api-key:}")
    private String apiKey;

    @Value("${doubao.model:doubao-pro-32k-241215}")
    private String model;

    @Value("${doubao.api-url:https://ark.cn-beijing.volces.com/api/v3/chat/completions}")
    private String apiUrl;

    private static final Pattern DATE_1 = Pattern.compile("(\\d{4})[-/](\\d{1,2})[-/](\\d{1,2})");
    private static final Pattern TIME_COLON = Pattern.compile("(\\d{1,2})[:：](\\d{1,2})");
    private static final Pattern TIME_DOT = Pattern.compile("(\\d{1,2})点(半|(\\d{1,2})分)?");
    private static final Pattern DURATION = Pattern.compile("(\\d+)\\s*(分钟|分|小时|h|H)");
    private static final Pattern ADVANCE = Pattern.compile("提前\\s*(\\d+)\\s*(分钟|分|小时|h|H)\\s*提醒");

    @Override
    public BizTask parseToTask(String text)
    {
        String input = StringUtils.trim(text);
        if (StringUtils.isEmpty(input))
        {
            BizTask task = new BizTask();
            task.setTaskName("新任务");
            task.setTaskContent("");
            task.setStatus("ToDo");
            task.setRemindEnabled(0);
            task.setRemindAdvanceMinutes(0);
            task.setRemindSent(0);
            return task;
        }

        // 优先使用豆包AI
        if (StringUtils.isNotEmpty(apiKey) && !apiKey.equals("your-api-key-here"))
        {
            try
            {
                BizTask aiTask = callDoubaoApi(input);
                if (aiTask != null)
                {
                    return aiTask;
                }
            }
            catch (Exception e)
            {
                log.warn("豆包AI调用失败，降级为规则解析: {}", e.getMessage());
            }
        }

        // 降级：规则解析
        return ruleBasedParse(input);
    }

    /**
     * 调用豆包AI解析自然语言为任务
     */
    private BizTask callDoubaoApi(String input)
    {
        log.info("====== 豆包AI调用开始，输入: {} ======", input);

        // 构建system prompt
        String systemPrompt = "你是一个任务管理助手，从用户输入中提取结构化任务信息。"
            + "\n\n【返回格式】严格JSON，不要markdown代码块，不要任何多余文字："
            + "\n{\"taskName\":\"str\",\"taskContent\":\"str\",\"status\":\"ToDo或Doing\",\"startTime\":\"yyyy-MM-dd HH:mm:ss或null\",\"endTime\":\"yyyy-MM-dd HH:mm:ss或null\",\"checkinType\":0或1或2或null,\"recurringType\":0或1或2或3,\"recurringEnabled\":0或1,\"recurringEndDate\":\"yyyy-MM-dd或null\"}"
            + "\n\n【字段规则】"
            + "\ntaskName：\"事件时间+动作\"，15字内。如\"9点跑步\"\"下午3点开会\"。不含对象、细节、打卡词"
            + "\ntaskContent：事件的具体细节，如\"和小美跑步\"\"和张三讨论项目进度\"。不含时间（已提取到startTime），不含打卡词（已提取到checkinType）"
            + "\nstartTime：任务开始时间，即用户希望开始关注/准备此事的时间"
            + "\nendTime：如能推断截止时间则填写，否则null"
            + "\nstatus：未到startTime=ToDo，已过startTime=Doing"
            + "\ncheckinType：提及拍照打卡=0，定位打卡=1，两者=2，未提及=null"
            + "\nrecurringType：0=非周期任务，1=每天，2=每周，3=每月"
            + "\nrecurringEnabled：0=不启用周期，1=启用周期"
            + "\nrecurringEndDate：周期任务的结束日期，格式yyyy-MM-dd。如果用户指定了有限时长（如\"接下来一周\"\"连续3天\"），则计算结束日期；如果没有指定结束时间则为null（表示无限期）"
            + "\n\n【重要规则】"
            + "\n1. \"X点提醒我Y点做某事\"：startTime=X点（提醒时间=开始时间），Y点是事件时间写进taskName"
            + "\n2. 周期任务识别：\"每天\"\"每日\"→recurringType=1；\"每周\"→recurringType=2；\"每月\"→recurringType=3"
            + "\n3. 有限周期：\"接下来一周每天\"→recurringEnabled=1, recurringEndDate=今天+7天；\"连续3天\"→recurringEndDate=今天+3天"
            + "\n4. 周期任务的startTime应设为下一次执行的时间（如果是\"接下来一周每天早上8点跑步\"，startTime=明天8点）"
            + "\n5. 如果用户没有提到周期性，则recurringType=0,recurringEnabled=0,recurringEndDate=null"
            + "\n\n今天日期：" + LocalDate.now().toString()
            + "\n\n【示例】"
            + "\n输入：今天下午3点提醒我4点要语文考试"
            + "\n返回：{\"taskName\":\"4点语文考试\",\"taskContent\":\"语文考试\",\"status\":\"ToDo\",\"startTime\":\""
            + LocalDate.now().toString() + " 15:00:00\",\"endTime\":null,\"checkinType\":null,\"recurringType\":0,\"recurringEnabled\":0,\"recurringEndDate\":null}"
            + "\n\n输入：每天早上8点跑步"
            + "\n返回：{\"taskName\":\"早上8点跑步\",\"taskContent\":\"跑步\",\"status\":\"ToDo\",\"startTime\":\""
            + LocalDate.now().plusDays(1).toString() + " 08:00:00\",\"endTime\":null,\"checkinType\":null,\"recurringType\":1,\"recurringEnabled\":1,\"recurringEndDate\":null}"
            + "\n\n输入：接下来一周每天早上8点跑步"
            + "\n返回：{\"taskName\":\"早上8点跑步\",\"taskContent\":\"跑步\",\"status\":\"ToDo\",\"startTime\":\""
            + LocalDate.now().plusDays(1).toString() + " 08:00:00\",\"endTime\":null,\"checkinType\":null,\"recurringType\":1,\"recurringEnabled\":1,\"recurringEndDate\":\""
            + LocalDate.now().plusDays(7).toString() + "\"}"
            + "\n\n输入：每周一下午2点开周会"
            + "\n返回：{\"taskName\":\"下午2点开周会\",\"taskContent\":\"开周会\",\"status\":\"ToDo\",\"startTime\":\""
            + LocalDate.now().toString() + " 14:00:00\",\"endTime\":null,\"checkinType\":null,\"recurringType\":2,\"recurringEnabled\":1,\"recurringEndDate\":null}"
            + "\n\n只返回JSON。";

        // 构建请求体
        JSONArray messages = new JSONArray();

        JSONObject systemMsg = new JSONObject();
        systemMsg.put("role", "system");
        systemMsg.put("content", systemPrompt);
        messages.add(systemMsg);

        JSONObject userMsg = new JSONObject();
        userMsg.put("role", "user");
        userMsg.put("content", input);
        messages.add(userMsg);

        JSONObject requestBody = new JSONObject();
        requestBody.put("model", model);
        requestBody.put("messages", messages);
        requestBody.put("temperature", 0.3);
        requestBody.put("max_tokens", 500);

        String jsonBody = requestBody.toJSONString();

        // 发送HTTP POST请求
        String response = httpPost(apiUrl, jsonBody, apiKey);

        if (StringUtils.isEmpty(response))
        {
            log.warn("豆包AI返回空响应");
            return null;
        }

        // 解析响应
        JSONObject respObj = JSON.parseObject(response);
        JSONArray choices = respObj.getJSONArray("choices");
        if (choices == null || choices.isEmpty())
        {
            log.warn("豆包AI响应无choices: {}", response);
            return null;
        }

        String content = choices.getJSONObject(0).getJSONObject("message").getString("content");
        log.info("====== 豆包AI返回内容: {} ======", content);
        if (StringUtils.isEmpty(content))
        {
            return null;
        }

        // 清理可能的markdown代码块标记
        content = content.trim();
        if (content.startsWith("```json"))
        {
            content = content.substring(7);
        }
        else if (content.startsWith("```"))
        {
            content = content.substring(3);
        }
        if (content.endsWith("```"))
        {
            content = content.substring(0, content.length() - 3);
        }
        content = content.trim();

        // 解析AI返回的JSON为BizTask
        JSONObject taskJson;
        try
        {
            taskJson = JSON.parseObject(content);
        }
        catch (Exception e)
        {
            log.warn("AI返回内容非有效JSON: {}", content);
            return null;
        }

        BizTask task = new BizTask();
        task.setTaskName(taskJson.getString("taskName"));
        task.setTaskContent(taskJson.getString("taskContent"));
        task.setStatus(taskJson.getString("status"));

        // 解析时间
        String startTimeStr = taskJson.getString("startTime");
        String endTimeStr = taskJson.getString("endTime");
        if (StringUtils.isNotEmpty(startTimeStr) && !"null".equals(startTimeStr))
        {
            task.setStartTime(parseDateTime(startTimeStr));
        }
        if (StringUtils.isNotEmpty(endTimeStr) && !"null".equals(endTimeStr))
        {
            task.setEndTime(parseDateTime(endTimeStr));
        }

        // 解析checkinType
        Integer checkinType = taskJson.getInteger("checkinType");
        task.setCheckinType(checkinType);

        // 解析周期任务字段
        Integer recurringType = taskJson.getInteger("recurringType");
        Integer recurringEnabled = taskJson.getInteger("recurringEnabled");
        task.setRecurringType(recurringType != null ? recurringType : 0);
        task.setRecurringEnabled(recurringEnabled != null ? recurringEnabled : 0);
        task.setRecurringCron(null);
        task.setRecurringParentId(null);

        // 解析周期结束日期
        String recurringEndDateStr = taskJson.getString("recurringEndDate");
        if (StringUtils.isNotEmpty(recurringEndDateStr) && !"null".equals(recurringEndDateStr))
        {
            task.setRecurringEndDate(parseDateOnly(recurringEndDateStr));
        }

        task.setRemindEnabled(0);
        task.setRemindAdvanceMinutes(0);
        task.setRemindSent(0);

        // 校正默认值
        if (StringUtils.isEmpty(task.getTaskName()))
        {
            task.setTaskName("新任务");
        }
        if (StringUtils.isEmpty(task.getStatus()))
        {
            task.setStatus("ToDo");
        }

        return task;
    }

    /**
     * 发送HTTP POST请求（带Authorization header）
     */
    private static String httpPost(String urlStr, String jsonBody, String apiKey)
    {
        HttpURLConnection conn = null;
        BufferedReader reader = null;
        try
        {
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setConnectTimeout(30000);
            conn.setReadTimeout(60000);
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setRequestProperty("Authorization", "Bearer " + apiKey);

            byte[] bodyBytes = jsonBody.getBytes(StandardCharsets.UTF_8);
            conn.setRequestProperty("Content-Length", String.valueOf(bodyBytes.length));

            try (OutputStream os = conn.getOutputStream())
            {
                os.write(bodyBytes);
                os.flush();
            }

            int responseCode = conn.getResponseCode();
            reader = new BufferedReader(new InputStreamReader(
                responseCode >= 200 && responseCode < 300 ? conn.getInputStream() : conn.getErrorStream(),
                StandardCharsets.UTF_8));

            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null)
            {
                sb.append(line);
            }
            String response = sb.toString();

            if (responseCode >= 200 && responseCode < 300)
            {
                return response;
            }
            else
            {
                log.warn("豆包AI请求失败 HTTP {}: {}", responseCode, response);
                return null;
            }
        }
        catch (Exception e)
        {
            log.error("豆包AI请求异常: {}", e.getMessage());
            return null;
        }
        finally
        {
            try
            {
                if (reader != null) reader.close();
                if (conn != null) conn.disconnect();
            }
            catch (Exception ignored) {}
        }
    }

    private static Date parseDateTime(String timeStr)
    {
        try
        {
            timeStr = timeStr.replace("/", "-");
            if (timeStr.length() == 10)
            {
                // 只有日期 yyyy-MM-dd
                LocalDate ld = LocalDate.parse(timeStr);
                return Date.from(ld.atStartOfDay(ZoneId.systemDefault()).toInstant());
            }
            else
            {
                // yyyy-MM-dd HH:mm:ss
                LocalDateTime ldt = LocalDateTime.parse(timeStr,
                    java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                return Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant());
            }
        }
        catch (Exception e)
        {
            return null;
        }
    }

    private static Date parseDateOnly(String dateStr)
    {
        try
        {
            dateStr = dateStr.replace("/", "-").trim();
            if (dateStr.length() > 10)
            {
                dateStr = dateStr.substring(0, 10);
            }
            LocalDate ld = LocalDate.parse(dateStr);
            return Date.from(ld.atStartOfDay(ZoneId.systemDefault()).toInstant());
        }
        catch (Exception e)
        {
            return null;
        }
    }

    /**
     * 规则解析（降级方案）
     */
    private BizTask ruleBasedParse(String input)
    {
        BizTask task = new BizTask();

        LocalDate date = parseDate(input);
        LocalTime time = parseTime(input);
        LocalDate baseDate = (date == null) ? LocalDate.now() : date;

        LocalDateTime start = null;
        if (time != null)
        {
            start = LocalDateTime.of(baseDate, time);
        }
        else if (date != null)
        {
            start = LocalDateTime.of(baseDate, LocalTime.of(9, 0));
        }

        Integer durationMinutes = parseDurationMinutes(input);
        LocalDateTime end = null;
        if (start != null && durationMinutes != null && durationMinutes > 0)
        {
            end = start.plusMinutes(durationMinutes);
        }

        String status = parseStatus(input);

        int remindEnabled = 0;
        int advanceMinutes = 0;
        if (input.contains("提醒"))
        {
            remindEnabled = 1;
            Integer adv = parseAdvanceMinutes(input);
            if (adv != null && adv >= 0)
            {
                advanceMinutes = adv;
            }
        }

        Integer checkinType = null;
        if (input.contains("打卡") || input.contains("签到"))
        {
            if (input.contains("拍照") && input.contains("定位"))
            {
                checkinType = 2;
            }
            else if (input.contains("拍照"))
            {
                checkinType = 0;
            }
            else if (input.contains("定位"))
            {
                checkinType = 1;
            }
            else
            {
                checkinType = 2;
            }
        }

        // 解析周期任务
        int recurringType = 0;
        int recurringEnabled = 0;
        Date recurringEndDate = null;
        if (input.contains("每天") || input.contains("每日") || input.contains("日常"))
        {
            recurringType = 1;
            recurringEnabled = 1;
        }
        else if (input.contains("每周") || input.contains("每个星期") || input.contains("每星期"))
        {
            recurringType = 2;
            recurringEnabled = 1;
        }
        else if (input.contains("每月") || input.contains("每个月"))
        {
            recurringType = 3;
            recurringEnabled = 1;
        }

        // 解析有限周期（如"接下来一周"、"连续3天"等）
        if (recurringEnabled == 1)
        {
            if (input.contains("一周") || input.contains("7天") || input.contains("七天"))
            {
                recurringEndDate = Date.from(LocalDate.now().plusDays(7).atStartOfDay(ZoneId.systemDefault()).toInstant());
            }
            else if (input.contains("两周") || input.contains("14天") || input.contains("十四天"))
            {
                recurringEndDate = Date.from(LocalDate.now().plusDays(14).atStartOfDay(ZoneId.systemDefault()).toInstant());
            }
            else if (input.contains("一个月") || input.contains("30天") || input.contains("三十天"))
            {
                recurringEndDate = Date.from(LocalDate.now().plusDays(30).atStartOfDay(ZoneId.systemDefault()).toInstant());
            }
            // 匹配"连续X天"
            Matcher daysMatch = Pattern.compile("连续\\s*(\\d+)\\s*天").matcher(input);
            if (daysMatch.find())
            {
                int days = Integer.parseInt(daysMatch.group(1));
                recurringEndDate = Date.from(LocalDate.now().plusDays(days).atStartOfDay(ZoneId.systemDefault()).toInstant());
            }
        }

        task.setTaskContent(input);
        task.setTaskName(buildTaskName(input));
        task.setStatus(status);
        task.setStartTime(toDate(start));
        task.setEndTime(toDate(end));
        task.setRemindEnabled(remindEnabled);
        task.setRemindAdvanceMinutes(advanceMinutes);
        task.setRemindTime(toDate(start));
        task.setRemindSent(0);
        task.setCheckinType(checkinType);
        task.setRecurringType(recurringType);
        task.setRecurringEnabled(recurringEnabled);
        task.setRecurringCron(null);
        task.setRecurringParentId(null);
        task.setRecurringEndDate(recurringEndDate);
        return task;
    }

    private static LocalDate parseDate(String text)
    {
        Matcher m = DATE_1.matcher(text);
        if (m.find())
        {
            int y = Integer.parseInt(m.group(1));
            int mo = Integer.parseInt(m.group(2));
            int d = Integer.parseInt(m.group(3));
            return LocalDate.of(y, mo, d);
        }
        if (text.contains("后天"))
        {
            return LocalDate.now().plusDays(2);
        }
        if (text.contains("明天"))
        {
            return LocalDate.now().plusDays(1);
        }
        if (text.contains("今天"))
        {
            return LocalDate.now();
        }
        return null;
    }

    private static LocalTime parseTime(String text)
    {
        Matcher m = TIME_COLON.matcher(text);
        if (m.find())
        {
            int h = Integer.parseInt(m.group(1));
            int min = Integer.parseInt(m.group(2));
            h = normalizeHour(text, h);
            min = Math.min(Math.max(min, 0), 59);
            return LocalTime.of(Math.min(Math.max(h, 0), 23), min);
        }

        Matcher m2 = TIME_DOT.matcher(text);
        if (m2.find())
        {
            int h = Integer.parseInt(m2.group(1));
            String halfOrMin = m2.group(2);
            int min = 0;
            if ("半".equals(halfOrMin))
            {
                min = 30;
            }
            else if (m2.group(3) != null)
            {
                min = Integer.parseInt(m2.group(3));
            }
            h = normalizeHour(text, h);
            min = Math.min(Math.max(min, 0), 59);
            return LocalTime.of(Math.min(Math.max(h, 0), 23), min);
        }
        return null;
    }

    private static int normalizeHour(String text, int hour)
    {
        if (hour >= 0 && hour <= 11)
        {
            if (text.contains("下午") || text.contains("晚上"))
            {
                return hour + 12;
            }
        }
        return hour;
    }

    private static Integer parseDurationMinutes(String text)
    {
        Matcher m = DURATION.matcher(text);
        if (!m.find())
        {
            return null;
        }
        int n = Integer.parseInt(m.group(1));
        String unit = m.group(2);
        if ("小时".equals(unit) || "h".equalsIgnoreCase(unit))
        {
            return n * 60;
        }
        return n;
    }

    private static Integer parseAdvanceMinutes(String text)
    {
        Matcher m = ADVANCE.matcher(text);
        if (!m.find())
        {
            return null;
        }
        int n = Integer.parseInt(m.group(1));
        String unit = m.group(2);
        if ("小时".equals(unit) || "h".equalsIgnoreCase(unit))
        {
            return n * 60;
        }
        return n;
    }

    private static String parseStatus(String text)
    {
        if (text.contains("已完成") || text.contains("完成"))
        {
            return "Done";
        }
        if (text.contains("进行中") || text.contains("正在"))
        {
            return "Doing";
        }
        return "ToDo";
    }

    private static String buildTaskName(String text)
    {
        String name = text;
        name = name.replaceAll("提前\\s*\\d+\\s*(分钟|分|小时|h|H)\\s*提醒", "");
        name = name.replaceAll("(\\d{4})[-/](\\d{1,2})[-/](\\d{1,2})", "");
        name = name.replaceAll("(\\d{1,2})[:：](\\d{1,2})", "");
        name = name.replaceAll("(\\d{1,2})点(半|(\\d{1,2})分)?", "");
        name = name.replaceAll("(\\d+)\\s*(分钟|分|小时|h|H)", "");
        name = name.replace("提醒", "");
        name = StringUtils.trim(name);
        if (StringUtils.isEmpty(name))
        {
            return "新任务";
        }
        return (name.length() > 50) ? name.substring(0, 50) : name;
    }

    private static Date toDate(LocalDateTime time)
    {
        if (time == null)
        {
            return null;
        }
        return Date.from(time.atZone(ZoneId.systemDefault()).toInstant());
    }
}
