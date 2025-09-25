//package com.psy.admin.dao;
//
//import com.psy.admin.entity.User;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.Pageable;
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.data.jpa.repository.Modifying;
//import org.springframework.data.jpa.repository.Query;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.util.List;
//
//public interface UserRepository extends JpaRepository<User,String> {
//
//
//    /**
//     * And --- 等价于 SQL 中的 and 关键字
//     * @param userId
//     * @param mobile
//     * @return
//     */
//     List<User> findByIdAndMobile(String userId, Integer mobile);
//
//
//    /**
//     *  or  ----等价于SQL中的or
//     * @param userId
//     * @param mobile
//     * @return
//     */
//     List<User> findByIdOrMobile(String userId, Integer mobile);
//
//
//    /**
//     *  between ----等价SQL中的between
//     * @param min
//     * @param max
//     * @return
//     */
//     List<User> findByMobileBetween(Integer min, Integer max);
//
//
//    /**
//     * lessThan   < 小于
//     * @param max
//     * @return
//     */
//     List<User> findByMobileLessThan(Integer max);
//
//
//    /**
//     * GreaterThan --- 等价于 SQL 中的">"
//     * @param min
//     * @return
//     */
//     List<User> findByMobileGreaterThan(Integer min);
//
//
//    /**
//     * IsNull --- 等价于 SQL 中的 "is null"
//     * @return
//     */
//     List<User> findByUserNameIsNull();
//
//    /**
//     * IsNotNull --- 等价于 SQL 中的 "is not null"
//     * @return
//     */
//     List<User> findByUserNameIsNotNull();
//
//
//    /**
//     * NotNull --- 与 IsNotNull 等价；
//     * @return
//     */
//     List<User> findByUserNameNotNull();
//
//
//    /**
//     * Like --- 等价于 SQL 中的 "like"
//     * @param userName
//     * @return
//     */
//     List<User> findByUserNameLike(String userName);
//
//
//
//
//    /**
//     * NotLike --- 等价于 SQL 中的 "not like"
//     * @param userName
//     * @return
//     */
//     List<User> findByUserNameNotLike(String userName);
//
//
//
//    /**
//     * OrderBy --- 等价于 SQL 中的 "order by"
//     * @return
//     */
//     List<User> findByUserNameNotNullOrderByMobileAsc();
//
//
//    /**
//     * Not --- 等价于 SQL 中的 "！ ="
//     * @param userName
//     * @return
//     */
//     List<User> findByUserNameNot(String userName);
//
//
//    //
//
//    /**
//     * In --- 等价于 SQL 中的 "in"
//     * @param userName
//     * @return
//     */
//     List<User> findByUserNameIn(String userName);
//
//
//    //
//
//    /**
//     * NotIn --- 等价于 SQL 中的 "not in"
//     * @param name
//     * @return
//     */
//     List<User> findByUserNameNotIn(String name);
//
//
//    /**
//     * 原生sql
//     * @param userName
//     * @param userId
//     */
//    @Query(value = "update User set user_name=? where user_id=? ", nativeQuery = true)
//    @Modifying
//    @Transactional
//    void updateOne(String userName, String userId);
//
//
//    /**
//     * 实现分页功能
//     * @param userName
//     * @param pageable
//     * @return
//     */
//    Page<User> findByUserNameNot(String userName, Pageable pageable);
//
//
//
//}
