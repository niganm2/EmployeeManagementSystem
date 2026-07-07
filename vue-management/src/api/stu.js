import request from "@/utils/request";

export const getStuList = (params) => request.get("/stus", { params });

export const addStuApi = (stu) => request.post("/stus", stu);

export const getStuById = (id) => request.get(`/stus/${id}`);

export const updateStuApi = (stu) => request.put("/stus", stu);

export const deleteStuApi = (id) => request.delete(`/stus/${id}`);

export const deleteStuBatchApi = (ids) => request.delete("/stus", { data: ids });
