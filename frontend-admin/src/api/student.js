import request from "./request";

export const getStudentPage = (params) => request.get("/students", { params });
export const getStudentById = (id) => request.get(`/students/${id}`);
export const createStudent = (data) => request.post("/students", data);
export const updateStudent = (id, data) => request.put(`/students/${id}`, data);
export const deleteStudent = (id) => request.delete(`/students/${id}`);
