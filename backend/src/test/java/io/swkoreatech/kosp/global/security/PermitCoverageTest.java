package io.swkoreatech.kosp.global.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URL;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.stereotype.Controller;
import org.springframework.util.ClassUtils;
import org.springframework.web.bind.annotation.RequestMapping;

import io.swkoreatech.kosp.global.security.annotation.Permit;

/**
 * 모든 컨트롤러 엔드포인트 메서드에 {@link Permit} 이 붙어 있는지 검사한다.
 * <p>SecurityConfig 는 anyRequest().permitAll() 이고 실제 검사는 PermissionAspect 의
 * {@code @Before("@annotation(permit)")} 가 한다. Aspect 는 실행되는 메서드 자체의 어노테이션만 보므로
 * 클래스·인터페이스(*Api)에 붙은 {@link Permit} 은 인정하지 않는다.</p>
 * <p>Spring 컨텍스트 없이 리플렉션만 사용한다.</p>
 */
class PermitCoverageTest {

    private static final String BASE_PACKAGE = "io.swkoreatech.kosp";

    @Test
    @DisplayName("요청 매핑이 있는 모든 컨트롤러 메서드에 @Permit 이 직접 붙어 있다")
    void everyEndpointHasPermit() {
        List<String> missing = findControllers()
            .flatMap(this::endpointMethods)
            .filter(method -> !method.isAnnotationPresent(Permit.class))
            .map(this::describe)
            .sorted()
            .toList();

        assertThat(missing)
            .withFailMessage("@Permit 누락 %d개:%n%s", missing.size(), String.join("\n", missing))
            .isEmpty();
    }

    private Stream<Class<?>> findControllers() {
        ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AnnotationTypeFilter(Controller.class));
        return scanner.findCandidateComponents(BASE_PACKAGE).stream()
            .map(BeanDefinition::getBeanClassName)
            .map(this::loadClass)
            .filter(this::isProductionClass);
    }

    private Stream<Method> endpointMethods(Class<?> controller) {
        return Arrays.stream(controller.getMethods())
            .filter(method -> method.getDeclaringClass() != Object.class)
            .filter(method -> !method.isBridge() && !method.isSynthetic())
            .filter(method -> Modifier.isPublic(method.getModifiers()))
            .filter(method -> AnnotatedElementUtils.hasAnnotation(method, RequestMapping.class));
    }

    /** 테스트 소스에 선언된 컨트롤러(예: 예외 핸들러 테스트용)는 제외한다. */
    private boolean isProductionClass(Class<?> type) {
        URL location = type.getProtectionDomain().getCodeSource().getLocation();
        URL testLocation = PermitCoverageTest.class.getProtectionDomain().getCodeSource().getLocation();
        return !Objects.equals(location, testLocation);
    }

    private Class<?> loadClass(String className) {
        return ClassUtils.resolveClassName(className, getClass().getClassLoader());
    }

    private String describe(Method method) {
        return method.getDeclaringClass().getName().substring(BASE_PACKAGE.length() + 1) + "#" + method.getName();
    }
}
