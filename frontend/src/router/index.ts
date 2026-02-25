import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Register from '../views/Register.vue'
import Dashboard from '../views/Dashboard.vue'
import Home from '../views/Home.vue'
import QuestionBank from '../views/QuestionBank.vue'
import InterviewList from '../views/InterviewList.vue'
import InterviewCreate from '../views/InterviewCreate.vue'
import InterviewRoom from '../views/InterviewRoom.vue'
import UserManagement from '../views/UserManagement.vue'
import UserProfile from '../views/UserProfile.vue'
import SystemLogs from '../views/SystemLogs.vue'
import SystemConfig from '../views/SystemConfig.vue'
import InviteHandler from '../views/InviteHandler.vue'
import CandidateAnalysis from '../views/CandidateAnalysis.vue'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: Login
  },
  {
    path: '/register',
    name: 'Register',
    component: Register
  },
  {
    path: '/invite/:code',
    name: 'InviteHandler',
    component: InviteHandler
  },
  {
    path: '/room/:id',
    name: 'InterviewRoom',
    component: InterviewRoom,
    meta: { requiresAuth: true }
  },
  {
    path: '/dashboard', // This is now a parent layout route
    component: Dashboard,
    meta: { requiresAuth: true },
    children: [
        {
            path: '', // /dashboard
            name: 'Home',
            component: Home
        },
        {
            path: '/interviews',
            name: 'InterviewList',
            component: InterviewList
        },
        {
            path: '/interviews/create',
            name: 'InterviewCreate',
            component: InterviewCreate,
            meta: { roles: ['ROLE_INTERVIEWER', 'ROLE_ADMIN'] }
        },
        {
            path: '/questions',
            name: 'QuestionBank',
            component: QuestionBank,
            meta: { roles: ['ROLE_INTERVIEWER', 'ROLE_ADMIN'] }
        },
        {
            path: '/users',
            name: 'UserManagement',
            component: UserManagement,
            meta: { roles: ['ROLE_ADMIN'] }
        },
        {
            path: '/profile',
            name: 'UserProfile',
            component: UserProfile
        },
        {
            path: '/logs',
            name: 'SystemLogs',
            component: SystemLogs,
            meta: { roles: ['ROLE_ADMIN'] }
        },
        {
            path: '/configs',
            name: 'SystemConfig',
            component: SystemConfig,
            meta: { roles: ['ROLE_ADMIN'] }
        },
        {
            path: '/analysis/candidates',
            name: 'CandidateAnalysis',
            component: CandidateAnalysis,
            meta: { roles: ['ROLE_ADMIN'] }
        }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, _from, next) => {
    const publicPages = ['/login', '/register', '/invite'];
    const authRequired = !publicPages.some(page => to.path.startsWith(page));
    const userStr = localStorage.getItem('user');
    const user = userStr ? JSON.parse(userStr) : null;
    const loggedIn = !!user;
  
    if (authRequired && !loggedIn) {
        next('/login');
    } else {
        if (to.meta.roles) {
            const allowedRoles = to.meta.roles as string[];
            // Support both old 'role' (string) and new 'roles' (array) formats if backend changed
            const userRoles = user.roles || (user.role ? [`ROLE_${user.role}`] : []);
            const hasRole = userRoles.some((role: string) => allowedRoles.includes(role));
            
            if (!hasRole) {
                // Redirect to dashboard or show error
                // message.error('无权访问此页面'); // Need to import message if used here, or just redirect
                next('/dashboard');
            } else {
                next();
            }
        } else {
            next();
        }
    }
});

export default router
