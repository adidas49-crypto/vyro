/* VYRO content sources: add-ons loaded with the app. Nothing in app.js needs to change to add one here.
   Each entry is either
     { feed: { vyroFeed: 1, name, rights, home, movies: [...] } }   a source feed written inline (same format as a feed link added in Settings)
   or
     { adapter: function (api) { return { id, name, rights, caps, rows, browse: function (q, cb) {...}, streams: function (film, cb) {...} }; } }
   A film: { id, title, year, plot, poster, backdrop, genres: [], languages: [], imdb: 'tt…', tmdb: 123,
             streams: [{ url: 'https://…', type: 'mp4' | 'hls' | 'dash', quality: '1080p', lang: 'en', label: '' }] }
   Only direct http(s) video addresses are played; anything else (torrents, magnet links, web pages) is refused by VYRO.
   Only add sources you have the right to watch, and say so in "rights". */
window.VYRO_SOURCES = (window.VYRO_SOURCES || []).concat([
  {
    id: 'openfilms', short: 'Open films',
    about: 'Sample source: the Blender Foundation\'s open films. Shows how a feed works; the addresses are public demonstration copies.',
    feed: {
      vyroFeed: 1,
      name: 'Open films (sample)',
      rights: 'Blender Foundation open films, released under Creative Commons Attribution (CC BY). (c) Blender Foundation | blender.org',
      home: 'https://studio.blender.org/films/',
      movies: [
        { id: 'bbb', title: 'Big Buck Bunny', year: 2008, imdb: 'tt1254207', genres: ['Animation', 'Comedy'], languages: ['en'],
          plot: 'A big, gentle rabbit takes his revenge on three bullies of the forest. A short open film by the Blender Foundation.',
          streams: [
            { url: 'https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4', type: 'mp4', quality: '720p', lang: 'en' },
            { url: 'http://ftp.itec.aau.at/datasets/DASHDataset2014/BigBuckBunny/2sec/BigBuckBunny_2s_onDemand_2014_05_09.mpd', type: 'dash', quality: '1080p', label: 'DASH test copy' }
          ] },
        { id: 'ed', title: 'Elephants Dream', year: 2006, imdb: 'tt0807840', genres: ['Animation', 'Sci-Fi'], languages: ['en'],
          plot: 'Two men explore a strange machine world that one of them believes he controls. The first Blender open film.',
          streams: [ { url: 'https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4', type: 'mp4', quality: '720p', lang: 'en' } ] },
        { id: 'sintel', title: 'Sintel', year: 2010, imdb: 'tt1727587', genres: ['Animation', 'Fantasy'], languages: ['en'],
          plot: 'A lonely young woman searches the world for the baby dragon she raised.',
          streams: [ { url: 'https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4', type: 'mp4', quality: '720p', lang: 'en' } ] },
        { id: 'tos', title: 'Tears of Steel', year: 2012, imdb: 'tt2285752', genres: ['Sci-Fi'], languages: ['en'],
          plot: 'In a future Amsterdam, scientists try to save the world from robots by restaging a painful moment from the past.',
          streams: [ { url: 'https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4', type: 'mp4', quality: '720p', lang: 'en' } ] }
      ]
    }
  }
]);
