package com.psy.admin.service;

import com.psy.admin.dao.AuthDao;
import com.psy.admin.dao.RoleDao;
import com.psy.admin.dto.AuthDto;
import com.psy.admin.dto.AuthFinder;
import com.psy.admin.entity.Auth;
import com.psy.admin.entity.Post;
import com.psy.admin.entity.Role;
import com.psy.admin.util.AccessDecision;
import com.psy.admin.util.AuthUtil;
import com.psy.base.*;
import com.psy.util.CheckUtil;
import com.psy.util.FuncUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.Predicate;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class AuthServImpl extends BaseSrvImpl implements AuthServ {

    @Autowired
    AuthDao authDao;
    @Autowired
    RoleDao roleDao;

    @Override
    public List<Auth> findAuth() {
        return authDao.findAuths();
    }

    List<Map> getMenuArray(List<Auth> auths) {
        List<Map> ja = new ArrayList();
        if (CheckUtil.isEmpty(auths)) {
            return ja;
        }
        //auth.Type=1 表示一级菜单项目
        auths.parallelStream()
                .filter(auth -> Auth.Type.目录.type.equals(auth.getType()))
                .forEach(auth -> {
                            Map<String, Object> cd = new HashMap();
                            cd.put("id", auth.getId());
                            cd.put("name", auth.getName());
                            cd.put("icon", !CheckUtil.isEmpty(auth.getIcon()) ? auth.getIcon() : "");
                            cd.put("type", auth.getType());
                            cd.put("value", !CheckUtil.isEmpty(auth.getValue()) ? auth.getValue() : "");
                            cd.put("path", Optional.ofNullable(auth.getValue()).orElse(""));

                            cd.put("spread", false);
                            cd.put("sort", auth.getSort());
                            cd.put("pid", 0);
                            cd.put("children", new ArrayList());
                            ja.add(cd);
                        }
                );


        //auth.Type=2 表示二级菜单项目
        auths.parallelStream()
                .filter(auth -> Auth.Type.菜单.type.equals(auth.getType()) && !CheckUtil.isEmpty(auth.getParentAuth()))
                .forEach(auth -> {
                    Map<String, Object> cd = new HashMap();
                    cd.put("id", auth.getId());
                    cd.put("name", auth.getName());
                    cd.put("icon", auth.getIcon() != null ? auth.getIcon() : "");
                    cd.put("type", auth.getType());
                    cd.put("value", auth.getValue() != null ? auth.getValue() : "");
                    cd.put("path", Optional.ofNullable(auth.getValue()).orElse(""));

                    //是否展开
                    cd.put("spread", false);
                    //是否是叶子节点
                    cd.put("isLeaf", true);

                    cd.put("sort", auth.getSort());
                    cd.put("pid", auth.getParentAuth().getId());
                    cd.put("children", new ArrayList());

                    //遍历一级菜单
                    ja.parallelStream()
                            .filter(map -> map.get("id").equals(cd.get("pid")))
                            .forEach(map -> {
                                List<Map> list = (List) map.get("children");
                                list.add(cd);
                                map.put("isLeaf", false);
                                map.put("children", list);
                            });
                });

        //auth.Type=3 表示三级菜单项目
        auths.parallelStream()
                .filter(auth -> Auth.Type.按钮.type.equals(auth.getType()) && !CheckUtil.isEmpty(auth.getParentAuth()))
                .forEach(auth -> {
                    Map<String, Object> cd = new HashMap();
                    cd.put("id", auth.getId());
                    cd.put("name", auth.getName());
                    cd.put("icon", auth.getIcon() != null ? auth.getIcon() : "");
                    cd.put("value", auth.getValue() != null ? auth.getValue() : "");
                    cd.put("path", Optional.ofNullable(auth.getValue()).orElse(""));

                    //是否展开
                    cd.put("spread", false);
                    //是否是叶子节点
                    cd.put("isLeaf", true);

                    cd.put("sort", auth.getSort());
                    cd.put("pid", auth.getParentAuth().getId());

                    //遍历二级菜单
                    ja.parallelStream()
                            .filter(map -> !CheckUtil.isEmpty(map.get("children")))
                            .forEach(map -> {
                                List<Map<String, Object>> list = (List) map.get("children");
                                list.parallelStream()
                                        .filter(map1 -> map1.get("id").equals(cd.get("pid")))
                                        .forEach(map1 -> {
                                            List<Map<String, Object>> list1 = (List) map1.get("children");
                                            list1.add(cd);
                                            map1.put("isLeaf", false);
                                            map1.put("children", list1);
                                        });
                            });
                });

        return ja;
    }


    @Override
    @Transactional
    public int create(final Auth auth) {
        if (!CheckUtil.isEmpty(auth.getPid()) && auth.getType() > 1) {
            Auth parentAuth = authDao.findById(auth.getPid()).orElse(null);
            auth.setParentAuth(parentAuth);
        }

        //去掉操作值空格
        if (!CheckUtil.isEmpty(auth.getValue())) {
            auth.setValue(auth.getValue().trim());
        }

        setBaseInfo(auth, null);

        auth.setStatus(StatusEnum.正常.status);
        authDao.save(auth);

        //刷新系统权限
        AccessDecision.setAllAuthList(findAuth());
        return 0;
    }

    @Override
    @Transactional
    public int update(final Auth auth) {

        Optional<Auth> opt = authDao.findById(auth.getId());
        if (!opt.isPresent()) {
            return 1;
        }

        Auth oldAuth = opt.get();

        if (!CheckUtil.isEmpty(auth.getPid()) && auth.getType() > 1) {
            Auth parentAuth = authDao.findById(auth.getPid()).orElse(null);
            auth.setParentAuth(parentAuth);
        }

        //去掉操作值空格
        if (!CheckUtil.isEmpty(auth.getValue())) {
            auth.setValue(auth.getValue().trim());
        }

        setBaseInfo(auth, oldAuth);
        auth.setStatus(oldAuth.getStatus());

        authDao.save(auth);

        //刷新系统权限
        AccessDecision.setAllAuthList(findAuth());

        return 0;
    }

    @Override
    @Transactional
    public int deleteAuth(final List<String> ids) {
        if (CheckUtil.isEmpty(ids)) {
            return 1;
        }

        List<Auth> list = authDao.findByIds(ids);
        list.forEach(u -> {
            u.setStatus(StatusEnum.已删除.status);
            setUpdateInfo(u);
            authDao.save(u);
        });
        return 0;

        /*try {
            authDao.deleteByIds(ids);

            //刷新系统权限
            AccessDecision.setAllAuthList(findAuth());
            return 0;
        } catch (Exception e) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return 1;
        }*/
    }

    @Override
    public Map findAuthById(String authId) {
        Auth auth = authDao.findById(authId).orElse(null);
        if(CheckUtil.isEmpty(auth)){
            return new HashMap();
        }

        return auth.getJson();
    }

    @Override
    public List findAuthParentChecked(String authId, String type) {
        List<Auth> auths = authDao.findMenus();
        if (CheckUtil.isEmpty(auths)) {
            return Arrays.asList();
        }

        List collect = auths.parallelStream()
                .filter(auth -> CheckUtil.isEmpty(authId) ? false : auth.getId().equals(authId))
                .filter(auth -> CheckUtil.isEmpty(type) ? false : auth.getType().equals(type))
                .collect(Collectors.toList());

        if (CheckUtil.isEmpty(collect)) {
            return Arrays.asList();
        }

        return getMenuArray(collect);
    }

    @Override
    public List findMenuRoleChecked(String roleId) {
        List ja = new ArrayList();

        Optional<Role> opt = roleDao.findById(roleId);
        if (!opt.isPresent()) {
            return ja;
        }

        //获取角色
        Role role = opt.get();
        Map gjo = new HashMap();

        Stream.of(Auth.GroupType.values()).forEach(groupType -> {
            //组名称
            gjo.put("groupType", groupType.name());
            //按组获取权限集合
            List<Auth> auths = authDao.findMenus(groupType.name());
            if (CheckUtil.isEmpty(role)) {
                gjo.put("menus", getMenuArray(auths));
            } else {
                List<Auth> collect = auths.parallelStream().filter(auth -> FuncUtil.CountSubStr(auth.getId(), role.getAuthIds()) > 0).collect(Collectors.toList());

                gjo.put("menus", getMenuArray(collect));
            }
            //结果集
            ja.add(gjo);
        });
        return ja;
    }

    @Override
    public Map findAuthAllJson(Finder f) {
        Page page = findAuthAll(f);
        if (CheckUtil.isEmpty(page)) {
            return ResultUtil.success(Arrays.asList()).p("total", 0);
        }

        List<Auth> auths = (List<Auth>) page.getItems();
        return ResultUtil.success(auths.parallelStream().map(Auth::getJson).collect(Collectors.toList())).p("total", page.getTotalCount());

    }

    Page findAuthAll(Finder f) {
        String hql = "select md from Auth md where 1=1 ";
        if (!StringUtils.isEmpty(f.getKeyword())) {
            if (f.getKeyword().indexOf("一级") >= 0) {
                hql += " and (md.type=1) ";
            } else if (f.getKeyword().indexOf("二级") >= 0) {
                hql += " and (md.type=2) ";
            } else if (f.getKeyword().indexOf("菜单") >= 0) {
                hql += " and (md.type=1 or md.type=2 or md.type=3) ";
            } else if (f.getKeyword().indexOf("操作") >= 0 || f.getKeyword().indexOf("权限") >= 0) {
                hql += " and (md.type=0) ";
            } else {
                hql += " and (locate('" + f.getKeyword() + "',md.name)>0 or locate('" + f.getKeyword() + "',md.icon)>0 or locate('" + f.getKeyword() + "',md.value)>0) ";
            }
        }
        hql += " order by md.pid,md.type,md.sort";
        return findPageByHql(hql, f.getPageSize(), f.getStartIndex());
    }

    @Override
    public List findAuthRoleChecked(String roleId) {
        List ja = new ArrayList();
        //获取角色
        Role role = roleDao.findById(roleId).orElse(null);
        if (CheckUtil.isEmpty(role)) {
            return ja;
        }

        Map gjo = new HashMap();
        Stream.of(Auth.GroupType.values()).forEach(groupType -> {
            List<Auth> list = authDao.findAuthsByGroup(groupType.name());
            //组名称
            gjo.put("groupType", groupType.name());
            //按组获取权限集合
            if (CheckUtil.isEmpty(role)) {
                gjo.put("auths", list.parallelStream().map(auth -> auth.getJson()).collect(Collectors.toList()));
            } else {
                gjo.put("auths", list.parallelStream().filter(auth -> FuncUtil.CountSubStr(auth.getId(), role.getAuthIds()) > 0).collect(Collectors.toList()));
            }
            //结果集
            ja.add(gjo);
        });
        return ja;
    }


    @Override
    public List<Auth> findAuthByRoleIds(final List<String> roleIds) {
        return authDao.findAuthByRoleIds(roleIds);
    }

    @Override
    public org.springframework.data.domain.Page<Auth> find(AuthFinder finder) {
        Specification query = (root, criteriaQuery, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(criteriaBuilder.isNotNull(root.get("id")));
            //状态集合
            if (!CheckUtil.isEmpty(finder.getStatusList())) {
                CriteriaBuilder.In status = criteriaBuilder.in(root.get("status"));
                finder.getStatusList().forEach(s -> status.value(s));
                predicates.add(status);
            }


            return criteriaQuery
                    .where(predicates.isEmpty() ? null : criteriaBuilder.and(predicates.toArray(new Predicate[0])))
                    .orderBy(criteriaBuilder.desc(root.get("updateTime")))
                    .getRestriction();
        };

        return authDao.findAll(query, PageRequest.of(finder.getPageNo(), finder.getPageSize()));
    }

    @Override
    public List<AuthDto> findMenuTree(String groupType, List<String> roleIds) {
        List<Auth> menus = authDao.findMenus(groupType);
        List<Auth> authIdsList = authDao.findMenuByRoleIds(roleIds);
        List<AuthDto> collect = menus
                .parallelStream()
                .filter(auth -> authIdsList.parallelStream().anyMatch(a->a.getId().equals(auth.getId())))
                .map(auth -> {
                    AuthDto authDto = new AuthDto();
                    BeanUtils.copyProperties(auth,authDto);
                    return authDto;
                })
                .collect(Collectors.toList());
        List<AuthDto> treeList = AuthUtil.getTreeList(collect);
        return treeList;
    }

    @Override
    public List<AuthDto> findMenuTree(String groupType) {
        List<Auth> menus = authDao.findMenus(groupType);
        List<AuthDto> collect = menus
                .parallelStream()
                .map(auth -> {
                    AuthDto authDto = new AuthDto();
                    BeanUtils.copyProperties(auth,authDto);
                    return authDto;
                })
                .collect(Collectors.toList());
        List<AuthDto> treeList = AuthUtil.getTreeList(collect);
        return treeList;
    }

    @Override
    public int start(String id) {
        Optional<Auth> opt = authDao.findById(id);
        if (!opt.isPresent()) {
            return 1;
        }

        Auth auth = opt.get();
        auth.setStatus(StatusEnum.正常.status);

        setUpdateInfo(auth);

        authDao.save(auth);
        return 0;
    }

    @Override
    public int stop(String id) {
        Optional<Auth> opt = authDao.findById(id);
        if (!opt.isPresent()) {
            return 1;
        }

        Auth auth = opt.get();
        auth.setStatus(StatusEnum.停用.status);
        setUpdateInfo(auth);

        authDao.save(auth);
        return 0;
    }



}
