import { createRouter, createWebHistory } from 'vue-router'
// 确保导入了所有页面...

const routes = [
    { path: '/login', component: () => import('../views/Login.vue') },
    { path: '/register', component: () => import('../views/Register.vue') },
    { path: '/dashboard', component: () => import('../views/Dashboard.vue') },
    { path: '/ai-consult', component: () => import('../views/AiConsult.vue') },
    { path: '/doctor-list', component: () => import('../views/DoctorList.vue') },
    { path: '/my-appt', component: () => import('../views/MyAppt.vue') },
    { path: '/medical-record', component: () => import('../views/MedicalRecord.vue') },
    { path: '/doctor-medical-records', component: () => import('../views/DoctorMedicalRecords.vue') },
    { path: '/notices', component: () => import('../views/NoticeList.vue') },
    { path: '/notice-detail/:id', component: () => import('../views/NoticeDetail.vue'), props: true },
    { path: '/user-profile', component: () => import('../views/UserProfile.vue') },
    { path: '/admin-user', component: () => import('../views/AdminUser.vue') },
    { path: '/admin-chart', component: () => import('../views/AdminChart.vue') },
    { path: '/appt-form', component: () => import('../views/AppointmentForm.vue') },
    { path: '/doctor-appointments', component: () => import('../views/DoctorAppointments.vue') },
    { path: '/doctor-consult', component: () => import('../views/DoctorConsult.vue') },
    { path: '/patient-consult', component: () => import('../views/PatientConsult.vue') },
    { path: '/dept-list', component: () => import('../views/DeptList.vue') },
    { path: '/drug-management', component: () => import('../views/DrugManagement.vue') },
    { path: '/chat-room', component: () => import('../views/ChatRoom.vue') },
    { path: '/weekly-report', component: () => import('../views/WeeklyReport.vue') },
    { path: '/hospital-info', component: () => import('../views/HospitalInfo.vue') },
    // 核心：访问根目录自动跳到登录
    { path: '/', redirect: '/login' }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

// 路由守卫：防止未登录访问
router.beforeEach((to, from, next) => {
    const user = localStorage.getItem('userInfo')
    if (to.path !== '/login' && to.path !== '/register' && !user) {
        next('/login')
    } else {
        // 如果用户已登录，检查权限
        const userInfo = JSON.parse(user || '{}')
        const userRole = userInfo.role
        
        // 定义需要特定角色才能访问的路由
        const adminRoutes = ['/admin-user', '/admin-chart', '/dept-list']
        const doctorRoutes = ['/doctor-appointments']
        const patientOnlyRoutes = ['/appt-form'] // 预约表单仅患者可访问
        
        if (adminRoutes.includes(to.path) && userRole !== 'ADMIN') {
            // 如果用户不是管理员但尝试访问管理员页面，重定向到首页
            next('/dashboard')
            return
        }
        
        if (doctorRoutes.includes(to.path) && userRole !== 'DOCTOR') {
            // 如果用户不是医生但尝试访问医生页面，重定向到首页
            next('/dashboard')
            return
        }
        
        if (patientOnlyRoutes.includes(to.path) && userRole !== 'PATIENT') {
            // 如果非患者用户尝试访问预约表单，重定向到首页
            next('/dashboard')
            return
        }
        
        next()
    }
})

export default router