cmake_minimum_required(VERSION 3.22.1)
project(nebula CXX)
set(CMAKE_CXX_STANDARD 17)
add_library(nebula SHARED jni.cpp)
