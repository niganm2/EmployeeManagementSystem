import axios from "axios";
import { ElMessage } from "element-plus";
import router from "@/router";

//创建axios实例对象
const request = axios.create({
  baseURL: "/api",
  timeout: 600000,
});

//axios的响应 request 拦截器 - 获取localStorage中的token
request.interceptors.request.use(
  (config) => {
    const user = JSON.parse(localStorage.getItem("user"));
    if (user && user.token) {
      config.headers.token = user.token;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

//axios的响应 response 拦截器
request.interceptors.response.use(
  (response) => {
    //成功回调
    return response.data;
  },
  (error) => {
    //失败回调
    if (error.response.status === 401) {
      //提示信息
      ElMessage.error("登陆超时！请重新登录");
      //跳转
      router.push("/login");
    }
    return Promise.reject(error);
  }
);

export default request;
