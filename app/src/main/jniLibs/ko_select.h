#ifndef DFROOT_KO_SELECT_H
#define DFROOT_KO_SELECT_H

#include <stddef.h>

struct KoImage {
    int kmi;
    int kver_major, kver_minor;
    const char *start, *end;
};

extern char dfroot_ko_12_5_10_start[],  dfroot_ko_12_5_10_end[];
extern char dfroot_ko_13_5_10_start[], dfroot_ko_13_5_10_end[];
extern char dfroot_ko_13_5_15_start[], dfroot_ko_13_5_15_end[];
extern char dfroot_ko_14_5_15_start[], dfroot_ko_14_5_15_end[];
extern char dfroot_ko_14_6_1_start[],  dfroot_ko_14_6_1_end[];
extern char dfroot_ko_15_6_6_start[],  dfroot_ko_15_6_6_end[];
extern char dfroot_ko_16_6_12_start[], dfroot_ko_16_6_12_end[];
extern char dfroot_ko_17_6_18_start[], dfroot_ko_17_6_18_end[];

static const struct KoImage dfroot_ko_images[] = {
    {12,  5, 10, dfroot_ko_12_5_10_start,  dfroot_ko_12_5_10_end},
    {13,  5, 10, dfroot_ko_13_5_10_start,  dfroot_ko_13_5_10_end},
    {13,  5, 15, dfroot_ko_13_5_15_start,  dfroot_ko_13_5_15_end},
    {14,  5, 15, dfroot_ko_14_5_15_start,  dfroot_ko_14_5_15_end},
    {14,  6,  1, dfroot_ko_14_6_1_start,   dfroot_ko_14_6_1_end},
    {15,  6,  6, dfroot_ko_15_6_6_start,   dfroot_ko_15_6_6_end},
    {16,  6, 12, dfroot_ko_16_6_12_start,  dfroot_ko_16_6_12_end},
    {17,  6, 18, dfroot_ko_17_6_18_start,  dfroot_ko_17_6_18_end},
};

#define DFROOT_KO_IMAGE_COUNT ((int)(sizeof(dfroot_ko_images) / sizeof(dfroot_ko_images[0])))

static const struct KoImage *select_ko_image(int kmi, int major, int minor,
                                             int *candidates, int *exact)
{
    const struct KoImage *hit = NULL, *best = NULL;
    int best_dist = 0, n = 0;

    if (candidates) *candidates = 0;
    if (exact) *exact = 0;

    for (int i = 0; i < DFROOT_KO_IMAGE_COUNT; i++) {
        const struct KoImage *c = &dfroot_ko_images[i];
        int d;

        if (c->kver_major != major || c->kver_minor != minor) continue;
        n++;
        if (c->kmi == kmi) hit = c;
        d = c->kmi > kmi ? c->kmi - kmi : kmi - c->kmi;
        if (!best || d < best_dist || (d == best_dist && c->kmi < best->kmi)) {
            best = c;
            best_dist = d;
        }
    }

    if (candidates) *candidates = n;
    if (!n) return NULL;
    if (exact) *exact = (hit != NULL);
    return hit ? hit : best;
}

#endif
