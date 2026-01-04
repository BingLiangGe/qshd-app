package com.gizwits.lease.work.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Date;
import java.util.List;

public class WorkDateDto {

	@JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
	private Date date;
	private List<WorkTimeDto> timeList;
	private boolean checked;

	public static class WorkTimeDto{
		@JsonFormat(pattern = "HH:mm", timezone = "GMT+8")
		private Date startTime;
		@JsonFormat(pattern = "HH:mm", timezone = "GMT+8")
		private Date endTime;
		boolean checked;

		public Date getStartTime() {
			return startTime;
		}

		public void setStartTime(Date startTime) {
			this.startTime = startTime;
		}

		public Date getEndTime() {
			return endTime;
		}

		public void setEndTime(Date endTime) {
			this.endTime = endTime;
		}

		public boolean isChecked() {
			return checked;
		}

		public void setChecked(boolean checked) {
			this.checked = checked;
		}
	}

	public Date getDate() {
		return date;
	}

	public void setDate(Date date) {
		this.date = date;
	}

	public List<WorkTimeDto> getTimeList() {
		return timeList;
	}

	public void setTimeList(List<WorkTimeDto> timeList) {
		this.timeList = timeList;
	}

	public boolean isChecked() {
		return checked;
	}

	public void setChecked(boolean checked) {
		this.checked = checked;
	}
}
