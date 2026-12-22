#include <cstdio>
#include <cstdlib>
#include <map>
#include "mesh.hpp"
#define CHECK(c) do { if (!(c)) { std::printf("GAGAL baris %d: %s\n", __LINE__, #c); std::exit(1); } } while (0)

static void closed(const Mesh& m) {   // tiap edge dipakai tepat 2 face, arah berlawanan
    std::map<std::pair<int,int>,int> e;
    for (auto& p : m.f) for (size_t k = 0; k < p.size(); k++) e[{p[k], p[(k+1)%p.size()]}]++;
    for (auto& kv : e) CHECK(kv.second == 1 && e.count({kv.first.second, kv.first.first}));
    CHECK((int)m.v.size() - (int)e.size()/2 + (int)m.f.size() == 2);
}
int main() {
    Mesh m = Mesh::cube();
    CHECK(m.v.size() == 8 && m.f.size() == 6); closed(m);
    CHECK(m.triangles().size() == 12*3*6);
    m.extrude(4, 1.0f);
    CHECK(m.v.size() == 12 && m.f.size() == 10); closed(m);
    CHECK(std::fabs(m.v[m.f[4][0]].y - 2.0f) < 1e-5f);
    CHECK(m.normal(4).y > 0.99f);
    bool threw = false; try { m.extrude(99, 1); } catch (const std::out_of_range&) { threw = true; } CHECK(threw);
    std::puts("Semua tes mesh lulus");
}
