<template>
  <div :class="{'has-logo': showLogo, 'is-collapse': isCollapse}" class="sidebar-container">
    <logo v-if="showLogo" :collapse="isCollapse" />
    <el-scrollbar wrap-class="scrollbar-wrapper">
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :collapse-transition="false"
        mode="vertical"
        class="sidebar-menu"
      >
        <sidebar-item
          v-for="(route, index) in sidebarRouters"
          :key="route.path + index"
          :item="route"
          :base-path="route.path"
        />
      </el-menu>
    </el-scrollbar>
  </div>
</template>

<script>
import { mapGetters } from "vuex"
import Logo from "./Logo"
import SidebarItem from "./SidebarItem"

export default {
  components: { SidebarItem, Logo },
  computed: {
    ...mapGetters(["sidebarRouters", "sidebar"]),
    activeMenu() {
      const route = this.$route
      const { meta, path } = route
      if (meta.activeMenu) {
        return meta.activeMenu
      }
      return path
    },
    showLogo() {
      return this.$store.state.settings.sidebarLogo
    },
    isCollapse() {
      return !this.sidebar.opened
    }
  }
}
</script>

<style scoped>
.sidebar-container {
  height: 100%;
  background: #ffffff;
  border-right: 1px solid #f0f0f0;
  overflow: hidden;
}

.sidebar-menu {
  border: none !important;
}

.is-collapse {
  width: 64px !important;
}

.has-logo {
  /deep/ .el-scrollbar {
    height: calc(100% - 50px);
  }
}

.scrollbar-wrapper {
  overflow-x: hidden !important;
}

.el-scrollbar__bar.is-vertical {
  right: 0px;
}
</style>
