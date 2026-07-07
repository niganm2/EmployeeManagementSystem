import request from "@/utils/request";

export const getEmpJobData = () => request.get("/report/empJobData");

export const getEmpGenderData = () => request.get("/report/empGenderData");

export const getEmpDeptData = () => request.get("/report/empDeptData");

export const getEmpEntryData = () => request.get("/report/empEntryData");
