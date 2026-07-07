import { createRouter, createWebHistory } from "vue-router";

import ClazzView from "@/views/clazz/index.vue";
import DeptView from "@/views/dept/index.vue";
import EmpView from "@/views/emp/index.vue";
import IndexView from "@/views/index/index.vue";
import LatoutView from "@/views/layout/index.vue";
import LogView from "@/views/log/index.vue";
import LoginView from "@/views/login/index.vue";
import EmpReportView from "@/views/report/emp/index.vue";
import StuReportView from "@/views/report/stu/index.vue";
import StuView from "@/views/stu/index.vue";

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: "/",
      name: "layout",
      component: LatoutView,
      redirect: "/index",
      children: [
        { path: "/index", name: "index", component: IndexView },
        { path: "/clazz", name: "clazz", component: ClazzView },
        { path: "/stu", name: "stu", component: StuView },
        { path: "/dept", name: "dept", component: DeptView },
        { path: "/emp", name: "emp", component: EmpView },
        { path: "/log", name: "log", component: LogView },
        { path: "/empReport", name: "empReport", component: EmpReportView },
        { path: "/StuReport", name: "StuReport", component: StuReportView },
      ],
    },
    { path: "/login", name: "login", component: LoginView },
  ],
});

router.beforeEach((to, from, next) => {
  const user = localStorage.getItem("user");
  if (!user && to.path !== "/login") {
    next("/login");
  } else {
    next();
  }
});

export default router;
