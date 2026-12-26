# ===== 构建阶段：Maven + JDK8 云端编译 =====
FROM maven:3.9-eclipse-temurin-8 AS builder
WORKDIR /build

# 阿里云 Maven 镜像加速（如部署环境可直连 Maven 中央仓库，可删除下面两行与 docker-settings.xml）
COPY docker-settings.xml /root/.m2/settings.xml

# 先拷贝 pom 预下载依赖，利用 Docker 层缓存
COPY pom.xml .
RUN mvn -B dependency:go-offline || true

# 拷贝源码并打包（跳过测试）
COPY src ./src
RUN mvn -B clean package -DskipTests

# ===== 运行阶段：仅 JRE，镜像更小 =====
FROM eclipse-temurin:8-jre
WORKDIR /app

ENV TZ=Asia/Shanghai
COPY --from=builder /build/target/*.jar app.jar

# 云托管服务监听端口需与控制台「服务端口」一致（本项目为 8080）
EXPOSE 8080

ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "/app/app.jar"]
