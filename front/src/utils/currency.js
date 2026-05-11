/**
 * @param {Record<string, number>} bynPerUnitMap — сколько BYN за 1 единицу валюты (BYN: 1)
 */
export function convertUsingBynPerUnit(amount, fromCurrency, toCurrency, bynPerUnitMap) {
    const from = fromCurrency || 'BYN';
    const to = toCurrency || 'BYN';
    if (from === to) {
        return amount;
    }
    const m = bynPerUnitMap || {};
    const toByn = (amt, cur) => (cur === 'BYN' ? amt : amt * (m[cur] ?? NaN));
    const fromByn = (byn, cur) => (cur === 'BYN' ? byn : byn / (m[cur] ?? NaN));
    const inByn = toByn(Number(amount), from);
    if (Number.isNaN(inByn)) {
        return NaN;
    }
    return fromByn(inByn, to);
}

export function ratesResponseToMap(data) {
    const map = { BYN: 1 };
    if (!data?.rates?.length) {
        return map;
    }
    for (const r of data.rates) {
        const code = r.currency;
        const raw = r.bynPerUnit ?? r.byn_per_unit;
        const v = raw != null ? Number(raw) : NaN;
        if (code && !Number.isNaN(v)) {
            map[code] = v;
        }
    }
    return map;
}
