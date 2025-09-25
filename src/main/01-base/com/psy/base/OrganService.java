package com.psy.base;

import com.psy.admin.entity.Dept;
import com.psy.admin.entity.User;
import com.psy.admin.service.DeptServ;
import com.psy.admin.service.PostServ;
import com.psy.admin.service.RoleServ;
import com.psy.admin.service.UserServ;
import com.psy.util.CheckUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrganService extends BaseSrvImpl{

    @Autowired
    UserServ userServ;
    @Autowired
    DeptServ deptServ;
    @Autowired
    RoleServ roleServ;
    @Autowired
    PostServ postServ;

    public User getUserById(String userId) {
        return userServ.findById(userId);
    }

    public Dept getDeptById(String id) {
        return deptServ.findById(id);
    }

    //获取当前用户所属的单位
/*
    public List<Dept> findOrgans() {
        List<Dept> depts = new ArrayList<>();
        User user = userServ.selectUserById(getUser().getUserId());

        if(CheckUtil.isEmpty(user.getDeptId())){
            return null;
        }

        Dept dept = getOrgan(user.getDeptId());

        //添加用户本单位
        depts.add(dept);

        //添加附加单位
        String deptIds = user.getDeptIds();
        if (!CheckUtil.isEmpty(deptIds)) {
            Arrays.asList(deptIds.split(","))
                    .stream()
                    .forEach(deptId -> {
                        Dept organ = getOrgan(deptId);
                        if (null != organ)
                            depts.add(organ);
                    });
        }

        //返回去重结果
        return depts.stream()
                .collect(Collectors.groupingBy(Dept::getDeptId))
                .values()
                .stream()
                .map(ds -> ds.get(0))
                .collect(Collectors.toList());
    }
*/

    //是否是单位
    public boolean isOrgan(String deptId) {
        Dept dept = getDeptById(deptId);
        return isOrgan(dept);
    }

    public boolean isOrgan(Dept dept) {
        if (Dept.TypeEnum.单位.name().equals(dept.getType()) ) {
            return true;
        } else {
            return false;
        }
    }

    //获取当前用户单位id
    public Dept getOrgan(String deptId) {
        Dept dept = getDeptById(deptId);
        if (null == dept) {
            return null;
        }

        if (isOrgan(dept.getType())) {
            return dept;
        }

        //默认为0的单位
        return getOrgan(dept.getPid());
    }

    //获取当前用户单位
    public Dept getOrgan() {
        if (CheckUtil.isEmpty(getUser().getDept())) {
            return null;
        }
        return getOrgan(getUser().getDept().getDeptId());
    }

    //判断传入的部门与当前用户是否是一个单位
    public boolean isSameOrgan(String deptId) {
        if (CheckUtil.isEmpty(deptId)) {
            return false;
        }
        if (CheckUtil.isEmpty(getOrgan(deptId))) {
            return false;
        }
        if (CheckUtil.isEmpty(getOrgan())) {
            return false;
        }
        return getOrgan(deptId).getDeptId().equals(getOrgan().getDeptId());
    }

    //获取当前用户角色key集合
  /*
    public List<String> getRolesByUserId(String userId) {
        return roleServ.findByUserId(userId).stream().collect(Collectors.toList());
    }
*/
    //获取当前用户岗位编号集合
  /*  public List<String> getPostsByUserId() {
        return postServ.selectPostsByUserId(getUser().getUserId())
                .stream().filter(p -> p.isFlag())
                .map(Post::getPostCode)
                .collect(Collectors.toList());
    }
*/
    //获取当前用户岗位编号集合
   /* public List<String> getPostsByUserId(String userId) {
        return postServ.selectPostsByUserId(userId).stream().filter(p -> p.isFlag()).map(Post::getPostCode).collect(Collectors.toList());
    }
*/
    //获取当前用户的岗位及部门id获取用户集合
    /*public List<User> getDeptLeader(String postCode,String deptId) {
        User user = new User();
        user.setDeptId(deptId);
        user.setDeptIds(getUser().getDeptIds());
        user.setPostCode(postCode);
        return userServ.selectUserListLikePostCode(user);
    }

    //根据角色及部门id获取用户信息
    public List<User> getByRoleAndDeptId(String roleKey,String deptId) {
        User user = new User();
        user.setDeptId(deptId);
        user.setDeptIds(getUser().getDeptIds());
        user.setRoleKey(roleKey);
        return userServ.selectUserListLikeRoleKey(user);
    }
*/

 /*
    //获取同一个单位的岗位用户
    public List<User> getByPostCode(String postCode) {
        return userServ.selectUserListByPostCode(postCode)
                .stream()
                .map(user -> {
//                    return new HashFMap<>().p("userId", user.getUserId()).p("userName", user.getUserName());

                    User user1 = new User();
                    user1.setUserId(user.getUserId());
                    user1.setUserName(user.getUserName());

                    return user1;
                })
                .collect(Collectors.toList());
    }

    //获取当前用户的单位主管
    public List<User>  getOrganLeader(String post) {
        return userServ.selectUserListByPostCodeOrgan(post);
    }

    //获取当前用户的单位主管
    public List<User>  getOrganLeaderWithOrganId(String post,String organId) {
        List<User> users = new ArrayList<>();
        List<Post> posts = postServ.selectPostAll().stream().filter(p -> p.getPostCode().contains(post) && p.getOrganId().equals(organId)).collect(Collectors.toList());
        posts.stream().forEach(p->{
            //获取本单位或附加单位的用户
            users.addAll(userServ.selectUserListByPostCodeOrgan(p.getPostCode()));
        });
        return users;
    }

    //通过岗位Code查询岗位信息
    public String selectPostByCode(String postCode){
        return postServ.selectPostByCode(postCode);
    }

*/
}
