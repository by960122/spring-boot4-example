package com.example.model.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 用户创建请求（Record：不可变、只读） Java 21 Record 特性：自动生成构造函数、getter、equals、hashCode、toString 使用 compact constructor 处理字段的简单转换和校验
 *
 * 全局配置(spring.jackson. property-naming-strategy) < @JsonNaming < @JsonProperty
 */
// @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record UserRequest(@NotBlank(message = "用户名不能为空") String userName,

                          @NotNull(message = "年龄不能为空") @Min(value = 0, message = "年龄不能小于 0") @Max(
                              value = 150, message = "年龄不能大于 150") Integer age) {
    // Java 21 Compact Constructor：在构造函数中处理简单逻辑
    public UserRequest {
        if (userName != null) {
            userName = userName.trim();
        }
    }
}
