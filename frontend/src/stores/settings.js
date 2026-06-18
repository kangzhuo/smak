import { defineStore } from 'pinia'
import * as userApi from '../api/user'

export const useSettingsStore = defineStore('settings', {
  state: () => ({
    settings: null,
    loaded: false
  }),
  actions: {
    async loadSettings() {
      try {
        const data = await userApi.getSettings()
        this.settings = data
        this.loaded = true
      } catch (e) {
        console.error('Failed to load settings', e)
      }
    },
    async updateSettings(newSettings) {
      const data = await userApi.updateSettings(newSettings)
      this.settings = data
    }
  }
})
