# audio/

`stotram_odia.json` points at `shiva_panchakshara.mp3` — the Shiva Panchakshara Stotram
chanted by Swami Omkarananda (Vedapuri), 1:58, 5.6 MB.

**The file is committed here on purpose.** Without the recording the app is only a
reader; with it, the verses light up as they are chanted. The archive.org copy it came
from is a user upload with no licence attached, so it could disappear — keeping the file
in the repository is what makes the app survive that.

The consequence: this repository now contains a third-party recording, so it is a
personal archive rather than a distributable product. Check with the rights holder before
distributing a build that contains it.

`scripts/fetch_audio.sh` re-downloads the same file and checks its MD5.

**Sync:** the timings in `stotram_odia.json` were measured from this exact file (see the
README), so if you replace the recording they no longer apply.
