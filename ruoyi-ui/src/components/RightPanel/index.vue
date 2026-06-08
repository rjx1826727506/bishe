<template>
  <div ref="rightPanel" :class="{show: show}" class="rightPanel">
    <div class="rightPanel-tabs"></div>
    <div class="rightPanel-content"></div>
  </div>
</template>

<script>
export default {
  name: 'RightPanel',
  props: {
    clickNotClose: {
      default: false,
      type: Boolean
    }
  },
  computed: {
    show: {
      get() {
        return this.$store.state.settings.showSettings
      },
      set() {
        this.$store.dispatch('settings/changeSetting', { key: 'showSettings', value: false })
      }
    }
  },
  mounted() {
    this.insertToBody()
  },
  beforeDestroy() {
    const elx = this.$refs.rightPanel
    elx.remove()
  },
  methods: {
    insertToBody() {
      const elx = this.$refs.rightPanel
      const body = document.querySelector('body')
      body.appendChild(elx)
    }
  }
}
</script>

<style scoped>
.rightPanel {
  background: #fff;
  box-shadow: 0px 0px 15px 0px rgba(0, 0, 0, 0.05);
  position: fixed;
  right: -1000px;
  top: 0;
  width: 300px;
  height: 100vh;
  z-index: 2000;
  transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
}

.show {
  right: 0;
}
</style>
