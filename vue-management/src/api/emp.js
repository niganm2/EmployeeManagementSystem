import request from "@/utils/request";

export const getEmpList = (params) => request.get("/emps", { params });

export const addEmpApi = (emp) => request.post("/emps", emp);

export const getEmpById = (id) => request.get(`/emps/${id}`);

export const updateEmpApi = (emp) => request.put("/emps", emp);

export const deleteEmpApi = (ids) => request.delete("/emps", { data: ids });

export const getDeptListApi = () => request.get("/depts");
