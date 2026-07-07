import request from "@/utils/request";

export const getLogList = (params) => request.get("/logs", { params });
