# P05 Technical Report — SHA-256

1. **Goal:** Produce a 256-bit SHA-2 digest for arbitrary byte input.
2. **Data structures:** Fixed 64-word message schedule, eight 32-bit state words and 64 round constants.
3. **Algorithm:** Append 1 bit, zero-pad to 448 mod 512, append original bit length, expand W[0..63], execute 64 rounds using Ch, Maj and rotate-right functions, then add working state to chaining state.
4. **Complexity:** O(n) time for n input bytes and O(1) auxiliary memory per 512-bit block (the padded input array is O(n)).
5. **Input/output:** UTF-8 string or byte array; 32-byte result / 64 lowercase hexadecimal characters.
6. **Tests:** Empty string, `abc`, block-boundary lengths, binary input compared with the JDK reference implementation.
7. **Visual output:** Not applicable to a cryptographic digest; hex output is printable.
8. **Limitations:** SHA-256 is a hash, not encryption or a password-storage scheme. Production code should use vetted cryptographic providers; this implementation is educational.


## Implementation notes

See the source packages and the focused design documents in this `docs/` directory.
