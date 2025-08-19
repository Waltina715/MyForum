package com.walnut.service.impl;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.walnut.constent.RedisConstant;
import com.walnut.exception.MyException;
import com.walnut.pojo.dto.LoginDto;
import com.walnut.pojo.dto.RegisterDto;
import com.walnut.pojo.dto.ResetPwdDto;
import com.walnut.pojo.entity.UserInfo;
import com.walnut.pojo.result.PageResult;
import com.walnut.pojo.result.Result;
import com.walnut.pojo.vo.LoginVo;
import com.walnut.pojo.vo.UserVo;
import com.walnut.properties.EmailProperty;
import com.walnut.properties.SystemProperty;
import com.walnut.service.IUserInfoService;
import com.walnut.service.UserService;
import com.walnut.utils.HttpUtils;
import jakarta.annotation.Resource;
import jakarta.mail.internet.MimeMessage;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * @Author walnut
 * @Date 2025/7/29 17:15
 */

@Service
@Slf4j
public class UserServiceImpl implements UserService {
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private EmailProperty emailProperty;

    @Resource
    private JavaMailSender mailSender;

    @Resource
    private IUserInfoService userInfoService;

    @Resource
    private SystemProperty systemProperty;

    @Override
    public ResponseEntity<org.springframework.core.io.Resource> createCodeImage(Integer type) {

        //org.springframework.core.io.Resource resource = new UrlResource("file:///C:\\Users\\86135\\Desktop\\文件\\赛飞儿.png");
        //使用hutool包生成验证码
        LineCaptcha lineCaptcha = CaptchaUtil.createLineCaptcha(200, 100, 5, 4);

        //获取到验证码
        String code = lineCaptcha.getCode();


        String typeString = null;
        //存入redis中
        //生成token标识返回给前端(过期时间为3分钟)
        String token = UUID.fastUUID().toString();
        if(type == 0){
            typeString = "register";
            stringRedisTemplate.opsForValue().set(RedisConstant.REGISTER_IMAGE_KEY+token,code,RedisConstant.REGISTER_IMAGE_EXPIRE_TIME, TimeUnit.MINUTES);
        } else if (type == 1) {
            typeString = "login";
            stringRedisTemplate.opsForValue().set(RedisConstant.LOGIN_IMAGE_KEY+token,code,RedisConstant.LOGIN_IMAGE_EXPIRE_TIME, TimeUnit.MINUTES);
        }


        //将验证码图片写入字节数组流
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        lineCaptcha.write(outputStream);

        //创建resource对象
        ByteArrayResource resource = new ByteArrayResource(outputStream.toByteArray());

        //构造响应头
        HttpHeaders headers = new HttpHeaders();
        headers.setCacheControl("no-cache, no-store"); // 禁止缓存
        headers.setPragma("no-cache");//禁止缓存
        headers.setContentType(MediaType.IMAGE_PNG); // 设置为图片类型


        //将token放入请求头中
        headers.add("code_"+typeString+"_token",token);

        //返回文件
        return ResponseEntity.ok()
                .headers(headers)
                .body(resource);
    }



    @Override
    public Result sendEmailCode(String email, Integer type) {


        try {
            //创建邮件
            MimeMessage mimeMessage = mailSender.createMimeMessage();

            //使用邮件发送helper，true 代表支持复杂的类型
            MimeMessageHelper mimeMessageHelper = new MimeMessageHelper(mimeMessage,true);

            //设置发件人
            mimeMessageHelper.setFrom(emailProperty.getEmail());

            //设置收件人
            mimeMessageHelper.setTo(email);

            //设置主题
            mimeMessageHelper.setSubject(type == 0 ? EmailProperty.REGISTER_SUBJECT : EmailProperty.RETRIEVE_PASSWORD_SUBJECT);

            //设置验证码
            //生成验证码
            String code = CaptchaUtil.createLineCaptcha(200, 100, 5, 4).getCode();
            //存入redis
            stringRedisTemplate.opsForValue().set(RedisConstant.EMAIL_CODE_KEY+email,code,RedisConstant.EMAIL_CODE_EXPIRE_TIME, TimeUnit.MINUTES);
            //写入邮件
            mimeMessageHelper.setText(EmailProperty.REGISTER_CONTENT+code+"，有效时间为："+RedisConstant.EMAIL_CODE_EXPIRE_TIME+"分钟");

            //发送邮件
            mailSender.send(mimeMessage);
        }catch (Exception e){
            log.error("发送邮件失败,{}",e.getMessage());
            throw new MyException("邮件发生失败");
        }

        return Result.success();

    }

    @Override
    public Result register(HttpServletRequest request, RegisterDto registerDto){

        //首先检验图片验证码是否正确（里面的参数校验已经由aop+自定义注解实现了）
        String checkCode = registerDto.getCheckCode();

        //获取到token
        String token = request.getHeader("code_register_token");
        String s = stringRedisTemplate.opsForValue().get(RedisConstant.REGISTER_IMAGE_KEY + token);

        if(StrUtil.isBlank(s) || !checkCode.equals(s)){
            throw new MyException("图片验证码错误");
        }

        //判断邮箱验证码
        String emailCode = registerDto.getEmailCode();
        String email = registerDto.getEmail();
        String s1 = stringRedisTemplate.opsForValue().get(RedisConstant.EMAIL_CODE_KEY + email);
        if(StrUtil.isBlank(s1) || !emailCode.equals(s1)){
            throw new MyException("邮箱验证码错误");
        }

        //查数据库
        Long count = userInfoService.query().eq("email", email).count();
        if(count > 0){
            throw new MyException("邮箱已注册");
        }

        //注册
        UserInfo userInfo = new UserInfo();
        userInfo.setEmail(email);
        userInfo.setPassword(registerDto.getPassword());
        userInfo.setNickName(registerDto.getNickName());

        //保存到数据库
        userInfoService.save(userInfo);

        return Result.success();
    }

    @Override
    public Result login(HttpServletRequest request, LoginDto loginDto) {



        //获取到token
        String loginCodeToken = request.getHeader("code_login_token");
        String s = stringRedisTemplate.opsForValue().get(RedisConstant.LOGIN_IMAGE_KEY + loginCodeToken);
        String checkCode = loginDto.getCheckCode();

        if(StrUtil.isBlank(s) || !checkCode.equalsIgnoreCase(s)){
            //清除图片验证码
            stringRedisTemplate.delete(RedisConstant.LOGIN_IMAGE_KEY + loginCodeToken);
            throw new MyException("图片验证码错误");
        }

        //首先判断账号密码是否匹配
        UserInfo user = userInfoService.query()
                .eq("email", loginDto.getEmail())
                .eq("password", loginDto.getPassword())
                .one();

        //登录失败
        if(user == null){
            //清除图片验证码
            stringRedisTemplate.delete(RedisConstant.LOGIN_IMAGE_KEY + loginCodeToken);
            return Result.fail("账号或密码错误!");
        }

        LoginVo loginVo = new LoginVo();
        BeanUtil.copyProperties(user,loginVo);

        //查看是否为管理员
        boolean contains = systemProperty.getAdminEmailList().contains(loginDto.getEmail());
        loginVo.setAdmin(contains);

        //登录成功，就需要获取到ip地址，从而调用第三方接口获取到省份
        String ipAddress = HttpUtils.getIpAddress(request);

        //通过get方式请求，查询到ip地址
        Map<String, String> map = new HashMap<>();
        map.put("ip", ipAddress);
        map.put("json","true");
        String result = HttpUtils.doGet("https://whois.pconline.com.cn/ipJson.jsp", map);

        if(StrUtil.isBlank(result)){
            loginVo.setProvince("未知");
        }
        //实际上map1为LinkedHashMap
        //然后也可以写成：
        //JSONObject jo = new JSONObject(result);
        //Object o1 = jo.get("pro");
        Map map1 = JSONUtil.toBean(result, Map.class);
        Object o = map1.get("pro");
        if(o == null){
            loginVo.setProvince("未知");
        }else {
            loginVo.setProvince((String)o);
        }

        //将登录信息存入redis
        //生成token
        String token = UUID.fastUUID().toString();
        loginVo.setToken(token);

        UserVo userVo = new UserVo();
        BeanUtil.copyProperties(loginVo,userVo);
        String jsonStr = JSONUtil.toJsonStr(userVo);

        stringRedisTemplate.opsForValue().set(RedisConstant.LOGIN_KEY+token,jsonStr,RedisConstant.LOGIN_KEY_EXPIRE_TIME, TimeUnit.MINUTES);

        return Result.success(loginVo);
    }

    @Override
    public Result resetPwd(ResetPwdDto resetPwdDto) {

        UserInfo one = userInfoService.query()
                .eq("email", resetPwdDto.getEmail())
                .eq("password", resetPwdDto.getOldPassword())
                .one();

        if(one == null){
            throw new MyException("密码有误");
        }

        UserInfo userInfo = new UserInfo();
        userInfo.setEmail(resetPwdDto.getEmail());
        userInfo.setPassword(resetPwdDto.getOldPassword());
        userInfoService.save(userInfo);
        return Result.success();
    }

    @Override
    public Result logout(HttpServletRequest request) {

        String token = request.getHeader("token");
        //从redis中移除
        stringRedisTemplate.delete(RedisConstant.LOGIN_KEY+token);
        return Result.success();
    }

    @Override
    public Result loadUserList(Integer pageNo, Integer pageSize, String nickNameFuzzy, Integer sex, Integer status) {

        if(pageNo == null || pageNo < 1 ){
            pageNo = 1;
        }
        if(pageSize == null || pageSize < 1 ){
            pageSize = 20;
        }

        Page<UserInfo> page = userInfoService.query()
                .like(nickNameFuzzy != null && !StrUtil.isBlank(nickNameFuzzy), "nick_name", nickNameFuzzy)
                .eq(sex != null, "sex", sex)
                .eq(status != null, "status", status)
                .page(new Page<>(pageNo, pageSize));

        PageResult pr = new PageResult();
        pr.setPageNo(pageNo);
        pr.setPageSize(pageSize);
        pr.setTotalCount(page.getTotal());
        pr.setList(page.getRecords());
        pr.setPageTotal(page.getRecords().size());
        return Result.success(pr);

    }

    @Override
    public Result updateUserStatus(Integer status, Long userId) {
        boolean update = userInfoService.update()
                .eq("user_id", userId)
                .set("status", status)
                .update();
        if(update){
            return Result.success();
        }else {
            return Result.fail("修改失败");
        }
    }


}
