#include "nyx_session.h"
#include <chrono>
#include <iostream>
#include <stdexcept>
#include <string>

using Clock = std::chrono::steady_clock;
static double millis(Clock::time_point start) {
    return std::chrono::duration<double, std::milli>(Clock::now() - start).count();
}
int main(int argc, char ** argv) {
    if (argc != 2) return 77;
    try {
        nyx::Session session;
        session.begin();
        auto start = Clock::now();
        session.load(argv[1], 512, 2);
        const double cold = millis(start);
        std::string expected;
        // One warmup and five measured paired thread-policy transitions.
        for (int trial = -1; trial < 5; ++trial) {
            for (int threads : {4, 2}) {
                session.begin();
                start = Clock::now();
                session.load(argv[1], 512, threads);
                const double setup = millis(start);
                std::string output;
                double ttft = -1;
                session.begin();
                start = Clock::now();
                const int count = session.generate({{"user", "What is the capital of France?"}}, 0, 32, 42,
                    [&](const std::string & piece) {
                        if (ttft < 0) ttft = millis(start);
                        output += piece;
                    });
                const double total = millis(start);
                if (count <= 0 || output.empty()) throw std::runtime_error("No real output");
                if (expected.empty()) expected = output;
                if (output != expected) throw std::runtime_error("Greedy output changed across thread policies");
                if (trial >= 0) {
                    std::cout << "{\"schema_version\":1,\"scope\":\"host_cpu\",\"trial\":" << trial
                              << ",\"threads\":" << threads << ",\"context\":512,\"batch\":256,\"microbatch\":128"
                              << ",\"kv\":\"f16\",\"temperature\":0,\"seed\":42,\"max_output_tokens\":32"
                              << ",\"cold_load_ms\":" << cold << ",\"thread_update_ms\":" << setup
                              << ",\"ttft_ms\":" << ttft << ",\"generation_ms\":" << total
                              << ",\"generated_tokens\":" << count << ",\"greedy_match\":true}\n";
                }
            }
        }
        session.unload();
        return 0;
    } catch (const std::exception & e) { std::cerr << e.what() << '\n'; return 1; }
}
