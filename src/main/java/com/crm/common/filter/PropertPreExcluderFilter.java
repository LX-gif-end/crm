package com.crm.common.filter;


import com.alibaba.fastjson2.filter.SimplePropertyPreFilter;

/**
 * @author NJ
 */
public class PropertPreExcluderFilter extends SimplePropertyPreFilter {
    public PropertPreExcluderFilter addExcludes(String... filters){
        for (String filter : filters) {
            this.getExcludes().add(filter);
        }
        return this;
    }
}
