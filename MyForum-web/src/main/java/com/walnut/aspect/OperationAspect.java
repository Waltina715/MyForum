package com.walnut.aspect;

import cn.hutool.core.util.ArrayUtil;
import cn.hutool.json.JSONUtil;
import com.walnut.annotation.GlobalInterceptor;
import com.walnut.annotation.ParamCheck;
import com.walnut.constent.RedisConstant;
import com.walnut.enums.Regex;
import com.walnut.exception.MyException;
import com.walnut.pojo.vo.UserVo;
import com.walnut.utils.RegexUtil;
import com.walnut.utils.UserHolder;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

/**
 * @Author walnut
 * @Date 2025/7/30 17:51
 * @说明 用于实现拦截器的切面操作
 */

@Component
@Aspect
@Slf4j
public class OperationAspect {


    private static final Class[] BASE_TYPE = {String.class,Integer.class};

    @Resource
    private StringRedisTemplate stringRedisTemplate;



    @Pointcut("@annotation(com.walnut.annotation.GlobalInterceptor)")
    public void pointCut() {}

    @Around("pointCut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {

        try {
            //获取到类对象实例
            Object target = joinPoint.getTarget();
            //获取到方法的实际传入参数
            Object[] args = joinPoint.getArgs();
            //获取到对应的方法签名
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            //获取到方法对象
            Method method = signature.getMethod();

            //获取到方法上是否有拦截器注解
            GlobalInterceptor globalInterceptor = method.getDeclaredAnnotation(GlobalInterceptor.class);
            if(globalInterceptor == null) {
                //如果没有就直接放行
                return joinPoint.proceed(args);
            }

            //如果要检验是否登录
            if(globalInterceptor.checkLogin()){
                //通过 RequestContextHolder 获取当前请求
                ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
                HttpServletRequest request = attributes.getRequest(); // 当前线程的请求对象

                //校验是否登录
                //从请求头中获取到token
                String token = request.getHeader("token");
                String s = stringRedisTemplate.opsForValue().get(RedisConstant.LOGIN_KEY + token);
                if(s == null) {
                    //用户未登录
                    throw new MyException("用户未登录");
                }

                UserVo userVo = JSONUtil.toBean(s, UserVo.class);
                //存起来
                UserHolder.setUser(userVo);
                //刷新有效时间
                stringRedisTemplate.expire(RedisConstant.LOGIN_KEY+token,RedisConstant.LOGIN_KEY_EXPIRE_TIME, TimeUnit.MINUTES);
            }


            //检验参数
            if(globalInterceptor.checkParam()){
                checkParamValue(args,method);
            }
            //返回执行结果
            return joinPoint.proceed(args);

        } catch (Exception e) {
            throw new MyException(e.getMessage());
        } finally {
            //无论如何都要释放资源
            UserHolder.removeUser();
        }

    }

    private void checkParamValue(Object[] args, Method method) throws IllegalAccessException {

        //获取到参数对象
        Parameter[] parameters = method.getParameters();

        //获取每个参数是否需要检验
        for (int i = 0; i < parameters.length; i++) {
            Object arg = args[i];
            Parameter parameter = parameters[i];

            ParamCheck paramCheck = parameter.getDeclaredAnnotation(ParamCheck.class);
            //如果没有注解，或者不需要检验就直接跳过
            if(paramCheck == null || !paramCheck.required()) {
                continue;
            }

            //判断该参数是基本数据类型或者字符串 还是 封装对象
            Class<?> type = parameter.getType();
            //如果是普通类型的就，正常处理
            if(ArrayUtil.contains(BASE_TYPE,type)){
                checkValue(arg,type,paramCheck);
            }else{
                //就到对象里面处理
                checkObjValue(arg,type);
            }

        }

    }

    /**
     * 检验封装对象里的参数
     * @param arg
     * @param type
     * @throws MyException
     */
    private void checkObjValue(Object arg, Class type) throws IllegalAccessException {

        if(arg == null) {
            throw new MyException("参数有误");
        }

        //获取每一个属性
        Field[] fields = type.getDeclaredFields();
        for (Field field : fields) {
            //获取到field上是否有检验注解
            ParamCheck paramCheck = field.getDeclaredAnnotation(ParamCheck.class);
            //如果没有，或者不需要，就跳过
            if(paramCheck == null || !paramCheck.required()) {
                continue;
            }

            //获取到对应字段的值
            field.setAccessible(true);//临时取消访问控制
            Object o = field.get(arg);
            Class type1 = field.getType();

            //检验每个参数
            checkValue(o,type1,paramCheck);
        }


    }

    //校验基本类型和String的参数校验
    private void checkValue(Object arg, Class type, ParamCheck paramCheck){

        //如果不需要校验就直接返回
        if(!paramCheck.required()) {
            return;
        }

        //如果要求不能为空，还为空就直接报异常
        if(paramCheck.notNull() && arg == null) {
            throw new MyException("参数错误");
        }

        //如果可以为空，参数为空，就直接返回不用校验
        if(arg == null){
            return;
        }

        //校验长度
        if(paramCheck.min() != -1 && arg.toString().length() < paramCheck.min()) {
            throw new MyException("长度太短错误");
        }
        if(paramCheck.max() != -1 && arg.toString().length() > paramCheck.max()) {
            throw new MyException("长度太长错误");
        }

        //校验正则表达式
        if (paramCheck.regex().equals(Regex.NO)){
            return;
        }
        if(!RegexUtil.match(paramCheck.regex().getRegex(),arg.toString())){
            throw new MyException("参数格式不符合");
        }

    }

}
