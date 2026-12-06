package com.rev.puzzles.framework.framework.impl;

import com.google.common.collect.ImmutableSet;
import com.google.common.reflect.ClassPath;
import com.rev.puzzles.framework.framework.ProblemLoader;
import com.rev.puzzles.framework.framework.problem.Problem;
import com.rev.puzzles.framework.framework.problem.ProblemCoordinate;
import com.rev.puzzles.framework.framework.problem.ProblemExecutionException;

import java.lang.annotation.Annotation;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.function.Predicate;

public final class AnnotationProblemLoader<A extends Annotation, C extends ProblemCoordinate<C>>
        implements ProblemLoader<C> {

    private final String packageToSearch;
    private final Class<A> annotationClazz;
    private final Function<A, C> coordinateMapper;
    private final Predicate<A> filter;
    private final Map<C, A> loadedAnnotations = new HashMap<>();

    public AnnotationProblemLoader(
            final String packageToSearch,
            final Class<A> annotationClazz,
            final Function<A, C> coordinateMapper) {
        this(packageToSearch, annotationClazz, coordinateMapper, a -> true);
    }

    public AnnotationProblemLoader(
            final String packageToSearch,
            final Class<A> annotationClazz,
            final Function<A, C> coordinateMapper,
            final Predicate<A> filter) {
        this.packageToSearch = packageToSearch;
        this.annotationClazz = annotationClazz;
        this.coordinateMapper = coordinateMapper;
        this.filter = filter;
    }


    @Override
    public SortedMap<C, Problem<?>> loadProblemsInRange(final C firstAocCoordinate, final C secondAocCoordinate) {
        final NavigableMap<C, Problem<?>> problems = loadProblems();

        if (problems.isEmpty()) {
            //TODO - Probably want some logging here!
            return null;
        }

        C fromKey = firstAocCoordinate;
        C toKey = secondAocCoordinate;
        if (fromKey == null) {
            fromKey = problems.firstKey();
            if (toKey == null) {
                toKey = problems.lastKey();
            }
        }
        if (toKey == null) {
            toKey = fromKey;
        }

        return problems.subMap(fromKey, true, toKey, true);
    }

    public Optional<A> getAnnotation(final C coordinate) {
        return Optional.ofNullable(loadedAnnotations.get(coordinate));
    }

    private NavigableMap<C, Problem<?>> loadProblems() {
        try {
            NavigableMap<C, Problem<?>> retval = new TreeMap<>(C::compareTo);
            ClassPath cp = ClassPath.from(DefaultProblemEngine.class.getClassLoader());
            ImmutableSet<ClassPath.ClassInfo> allClasses = cp.getTopLevelClassesRecursive(packageToSearch);
            for (ClassPath.ClassInfo classInfo : allClasses) {
                Class<?> clazz = classInfo.load();
                for (Method method : clazz.getDeclaredMethods()) {
                    final A annotation = method.getAnnotation(annotationClazz);
                    if (annotation != null && filter.test(annotation)) {
                        final C apply = coordinateMapper.apply(annotation);
                        loadedAnnotations.put(apply, annotation);

                        Object instance = clazz.getConstructor().newInstance();
                        Problem<?> problem = (loader) -> {
                            try {
                                return method.invoke(instance, loader);
                            } catch (IllegalAccessException e) {
                                throw new RuntimeException(String.format("Could not load problem %s", apply), e);
                            } catch (InvocationTargetException e) {
                                throw new ProblemExecutionException("Execution of problem failed",
                                        e.getTargetException());
                            }
                        };
                        retval.put(apply, problem);
                    }
                }
            }
            return retval;
        } catch (Exception e) {
            return Collections.emptyNavigableMap();
        }
    }
}
