import request from "./request";

export const getUserPage = (params) => request.get("/users", { params });
export const createUser = (data) => request.post("/users", data);
export const updateUser = (id, data) => request.put(`/users/${id}`, data);
export const deleteUser = (id) => request.delete(`/users/${id}`);
export const updateUserStatus = (id, status) =>
  request.put(`/users/${id}/status`, null, { params: { status } });
