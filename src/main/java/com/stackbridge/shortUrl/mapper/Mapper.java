package com.stackbridge.shortUrl.mapper;

public interface Mapper<E, D> {

    D toDto(E entity);

}
