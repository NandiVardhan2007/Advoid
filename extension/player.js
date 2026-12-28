(() => {
  'use strict';
  function clean(player) {
    if (!player || typeof player !== 'object') return;
    for (const key of ['adPlacements', 'playerAds', 'adSlots']) {
      if (Array.isArray(player[key])) {
        Reflect.deleteProperty(player, key);
      }
    }
  }

  function inspect(value) {
    try {
      if (value?.videoDetails?.videoId || value?.streamingData) clean(value);
      clean(value?.playerResponse);
      clean(value?.response?.playerResponse);
      const sequence = value?.reelWatchSequenceResponse ?? value;
      if (Array.isArray(sequence?.entries)) {
        const keep = sequence.entries.filter(item =>
          item?.command?.reelWatchEndpoint?.adClientParams?.isAd !== true);
        if (keep.length !== sequence.entries.length) sequence.entries = keep;
      }
      if (Array.isArray(value)) {
        for (const part of value) clean(part?.playerResponse);
      }
    } catch { /* Preserve playback when a page object is read-only. */ }
    return value;
  }

  for (const key of ['ytInitialPlayerResponse', 'playerResponse']) {
    const existing = Object.getOwnPropertyDescriptor(window, key);
    if (existing) {
      clean(existing.value);
      continue;
    }
    let current;
    Object.defineProperty(window, key, {
      configurable: true, enumerable: true,
      get() { return current; },
      set(value) { clean(value); current = value; }
    });
  }

  const parse = JSON.parse;
  JSON.parse = function (...args) {
    const value = Reflect.apply(parse, this, args);
    return args.length < 2 ? inspect(value) : value;
  };
  const read = Response.prototype.json;
  Response.prototype.json = function (...args) {
    return Reflect.apply(read, this, args).then(inspect);
  };
})();


