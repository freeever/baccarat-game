export const BASE_URL: string = "http://localhost:8080/api";

export const BACCARAT_URL_MAPPING: { [key: string]: string } = {
  algorithm1: `${BASE_URL}/v1/baccarat/play`,
  algorithm2: `${BASE_URL}/v2/baccarat/play`,
  algorithm3: `${BASE_URL}/v3/baccarat/play`,
  algorithm4: `${BASE_URL}/v4/baccarat/play`,
  algorithm6: `${BASE_URL}/v6/baccarat/play`
};

export const BACCARAT_URL_MAX_PLAYER_LOST: string = `${BASE_URL}/max-playerbalance-lost`;
