package com.clovsoft.license.util;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.annotation.JSONField;

import java.io.Serializable;

/**
 * Created by Jesse on 2014/10/10.
 */
public class DataTableResponse implements Serializable {
    @JSONField(name = "recordsTotal")
    private long recordsTotal;

    @JSONField(name = "recordsFiltered")
    private long recordsFiltered;

    @JSONField(name="draw")
    private int draw;

    @JSONField(name = "data")
    private JSONArray data = new JSONArray();

    public DataTableResponse() {
    }

    public DataTableResponse(JSONArray data) {
        this.data = data;
    }

    public DataTableResponse(long recordsTotal, long recordsFiltered, int draw, JSONArray data) {
        this.recordsTotal = recordsTotal;
        this.recordsFiltered = recordsFiltered;
        this.draw = draw;
        this.data = data;
    }

    public long getRecordsTotal() {
        return recordsTotal;
    }

    public void setRecordsTotal(long recordsTotal) {
        this.recordsTotal = recordsTotal;
    }

    public long getRecordsFiltered() {
        return recordsFiltered;
    }

    public void setRecordsFiltered(long recordsFiltered) {
        this.recordsFiltered = recordsFiltered;
    }

    public int getDraw() {
        return draw;
    }

    public void setDraw(int draw) {
        this.draw = draw;
    }

    public JSONArray getData() {
        return data;
    }

    public void setData(JSONArray pagedRecords) {
        this.data = pagedRecords;
    }
}

