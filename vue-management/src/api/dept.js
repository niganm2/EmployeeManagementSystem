import request from "@/utils/request";

//查询全部部门数据
export const getDeptList = () => request.get("/depts");

//新增部门
export const addApi = (dept) => request.post("/depts", dept);

//查询回显：根据部门id查询部门数据
export const queryByIdApi = (id) => request.get(`/depts/${id}`);

//修改部门
export const updateApi = (dept) => request.put("/depts", dept);

//删除部门
export const deleteByIdApi = (id) => request.delete(`/depts/${id}`);

//批量删除部门
export const deleteDeptBatchApi = (ids) => request.delete("/depts", { data: ids });
