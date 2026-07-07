import request from "@/utils/request";

export const getClazzList = (params) => request.get("/clazzs", { params });

export const addClazzApi = (clazz) => request.post("/clazzs", clazz);

export const getClazzById = (id) => request.get(`/clazzs/${id}`);

export const updateClazzApi = (clazz) => request.put("/clazzs", clazz);

export const deleteClazzApi = (id) => request.delete(`/clazzs/${id}`);
