//package com.starquant.admin.dao.entity;
//
//import com.starquant.core.constant.HedgeFlag;
//import com.starquant.core.constant.ModuleState;
//import com.starquant.core.constant.ModuleUsage;
//import jakarta.persistence.*;
//import lombok.Data;
//import lombok.EqualsAndHashCode;
//import lombok.experimental.Accessors;
//
//@EqualsAndHashCode(callSuper = true)
//@Accessors(chain = true)
//@Data
//@Entity
//@Table(name = "module")
//public class ModuleEntity extends BaseEntity {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private int id;
//
//    @Column(nullable = false, length = 32)
//    private String name;
//
//    @Enumerated(EnumType.STRING)
//    @Column(nullable = false, length = 16)
//    private HedgeFlag hedge;
//
//    @Enumerated(EnumType.STRING)
//    @Column(nullable = false, length = 16)
//    private ModuleUsage usage;
//
//    /***
//     * 模组状态
//     */
//    @Enumerated(EnumType.STRING)
//    @Column(nullable = false, length = 32)
//    private ModuleState state;
//
//    /**
//     * 模组启用状态
//     */
//    private boolean enabled;
//
//    /**
//     * 只平仓状态
//     */
//    private boolean closeOnly;
//
//    /**
//     * 初始权益
//     */
//    private double initBalance;
//
//    /**
//     * 默认手数
//     */
//    private double defaultVolume = 1;
//
//    /**
//     * bar周期
//     */
//    private int barDuration;
//
//    /**
//     * 缓存数据大小
//     */
//    private int cacheDataSize;
//
//    /**
//     * 预热数据天数
//     */
//    private int daysOfDataForPreparation;
//}
