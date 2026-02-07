import request from "./request";

export const getLogPage = (params) => request.get("/logs", { params });

export const getTodayLogCount = () => request.get("/logs/today-count");
