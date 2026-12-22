#pragma once
#include <cmath>
#include <stdexcept>
#include <vector>
struct V { float x, y, z; };
inline V operator+(V a, V b) { return {a.x+b.x, a.y+b.y, a.z+b.z}; }
inline V operator-(V a, V b) { return {a.x-b.x, a.y-b.y, a.z-b.z}; }
inline V operator*(V a, float s) { return {a.x*s, a.y*s, a.z*s}; }

struct Mesh {
    std::vector<V> v;
    std::vector<std::vector<int>> f;   // polygon, CCW dilihat dari luar

    static Mesh cube() {
        Mesh m;
        m.v = {{-1,-1,-1},{1,-1,-1},{1,1,-1},{-1,1,-1},{-1,-1,1},{1,-1,1},{1,1,1},{-1,1,1}};
        m.f = {{0,3,2,1},{4,5,6,7},{0,4,7,3},{1,2,6,5},{3,7,6,2},{0,1,5,4}};
        return m;
    }
    V normal(int i) const {
        const auto& p = f.at(i);
        V a = v[p[1]] - v[p[0]], b = v[p[2]] - v[p[0]];
        V n = {a.y*b.z-a.z*b.y, a.z*b.x-a.x*b.z, a.x*b.y-a.y*b.x};
        float l = std::sqrt(n.x*n.x+n.y*n.y+n.z*n.z);
        return l > 0 ? n * (1/l) : n;
    }
    void extrude(int i, float d) {
        if (i < 0 || i >= (int)f.size()) throw std::out_of_range("face");
        V n = normal(i);
        std::vector<int> old = f[i], top;
        for (int id : old) { top.push_back((int)v.size()); V p = v[id] + n*d; v.push_back(p); }
        for (size_t k = 0; k < old.size(); k++) {
            size_t j = (k+1) % old.size();
            f.push_back({old[k], old[j], top[j], top[k]});
        }
        f[i] = top;
    }
    std::vector<float> triangles() const {   // posisi xyz + normal xyz
        std::vector<float> out;
        for (int i = 0; i < (int)f.size(); i++) {
            V n = normal(i);
            for (size_t k = 1; k+1 < f[i].size(); k++)
                for (int id : {f[i][0], f[i][k], f[i][k+1]})
                    out.insert(out.end(), {v[id].x, v[id].y, v[id].z, n.x, n.y, n.z});
        }
        return out;
    }
};
