# Starfix's Giveaway Mod

Client-side Fabric mod for Minecraft 26.3. Needs Fabric Loader 0.19.5+ and Fabric API.

## Build on GitHub (nothing to install)
1. Create a new repository on github.com.
2. "Add file" > "Upload files": drag in everything from this folder, then commit.
3. Check that `.github/workflows/build.yml` is there. If it is not, use "Add file" > "Create new file",
   type that path as the name and paste the file's contents.
4. Open the "Actions" tab, wait for the build, and download `starfix-giveaway-mod` at the bottom of the run.
5. Unzip it and put `starfix-giveaway-mod-1.0.0+26.3.jar` (not `-sources`) in your `mods` folder with Fabric API.

If the build is red, open the failed step and copy the error lines.

## Use
1. Type `/gw`.
2. Fill in the prize, join time, Twitch channel and/or YouTube live link.
3. Pick a game, then "Open giveaway". Viewers type `!join <username>`.
4. When the timer ends the game starts. The winner's name is copied to your clipboard; you pay the prize yourself.

"Add 10 test players" then "Start game now" lets you try the games without a stream.

## Good to know
- Twitch is read anonymously. YouTube is read from the public chat page (unofficial, may break).
- Skins come from mc-heads.net, so entrant names are sent to that site.
- Every entrant has the same chance of winning. Max 200 entrants.
- Check your server's rules about giveaways before using it there.
