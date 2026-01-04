package com.gizwits.lease.model;

import java.util.List;

import lombok.Data;

@Data
public class DeviceLocationGpsModel {
	private int result = 0; //0:成功，非0失败
	private String mac;
    private String did;
    private List<DeviceLocationGpsObject> data;
    private String msg;
}
/*
{
  "mac": "string",
  "did": "string",
  "data": [
    {
      "longitude": "string",
      "latitude": "string",
      "created_at": 0
    }
  ]
}
*/