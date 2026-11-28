package com.doupo.controller.user;

import com.doupo.constant.JwtClaimsConstant;
import com.doupo.dto.UserLoginDTO;
import com.doupo.entity.User;
import com.doupo.properties.JwtProperties;
import com.doupo.result.Result;
import com.doupo.service.UserService;
import com.doupo.utils.JwtUtil;
import com.doupo.vo.UserLoginVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user/user")
@Api(tags = "C端-用户相关接口")
@Slf4j
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final JwtProperties jwtProperties;

    /**
     * 微信登录
     * @param userLoginDTO
     * @return
     */
    @PostMapping("/login")
    @ApiOperation("微信登录")
    public Result<UserLoginVO> login(@RequestBody UserLoginDTO userLoginDTO){
        log.info("微信用户登录：{}", userLoginDTO);

        // H5 本地预览：后端未配置微信小程序凭据时生成演示用户，不调用微信接口
        if (userLoginDTO.getCode() != null && userLoginDTO.getCode().startsWith("demo:")) {
            User demoUser = userService.demoLogin(userLoginDTO.getCode().substring("demo:".length()));
            Map<String, Object> demoClaims = new HashMap<>();
            demoClaims.put(JwtClaimsConstant.USER_ID, demoUser.getId());
            String demoTicket = JwtUtil.createJWT(jwtProperties.getUserSecretKey(), jwtProperties.getUserTtl(), demoClaims);
            return Result.success(UserLoginVO.builder()
                    .id(demoUser.getId())
                    .openid(demoUser.getOpenid())
                    .token(demoTicket)
                    .build());
        }

        //微信登录
        User user = userService.wxLogin(userLoginDTO);

        //为微信用户生成JWT令牌
        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.USER_ID, user.getId());
        String token = JwtUtil.createJWT(jwtProperties.getUserSecretKey(), jwtProperties.getUserTtl(), claims);

        UserLoginVO userLoginVO = UserLoginVO.builder()
                .id(user.getId())
                .openid(user.getOpenid())
                .token(token)
                .build();
        return Result.success(userLoginVO);
    }

}
