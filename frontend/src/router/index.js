import { createRouter, createWebHistory } from 'vue-router'
import FloorPlan from '../views/FloorPlan.vue'
import DangerRecords from '../views/DangerRecords.vue'
import TestPanel from '../views/TestPanel.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      name: 'FloorPlan',
      component: FloorPlan,
    },
    {
      path: '/records',
      name: 'DangerRecords',
      component: DangerRecords,
    },
    {
      path: '/test',
      name: 'TestPanel',
      component: TestPanel,
    },
  ],
})

export default router
