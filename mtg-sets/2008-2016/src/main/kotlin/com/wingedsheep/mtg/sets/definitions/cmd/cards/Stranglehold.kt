package com.wingedsheep.mtg.sets.definitions.cmd.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.PlayersCantSearchLibraries
import com.wingedsheep.sdk.scripting.SkipExtraTurns
import com.wingedsheep.sdk.scripting.references.Player

val Stranglehold = card("Stranglehold") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Your opponents can't search libraries.\n" +
        "If an opponent would begin an extra turn, that player skips that turn instead."

    staticAbility {
        ability = PlayersCantSearchLibraries(affected = Player.EachOpponent)
    }
    replacementEffect(SkipExtraTurns(EventPattern.ExtraTurnEvent(Player.EachOpponent)))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "136"
        artist = "John Stanko"
        flavorText = "The correct answer to a barbarian's riddle is to choke on your cleverness and die."
        imageUri = "https://cards.scryfall.io/normal/front/1/0/10a4d051-8e13-47c1-bfd6-17ab44670250.jpg?1783941203"
        ruling("2011-09-22", "Effects that instruct your opponents to reveal or look at cards from the top of their libraries will still work. Only effects that use the word “search” are affected.")
        ruling("2011-09-22", "If an opponent’s extra turn is created while Stranglehold is on the battlefield, but Stranglehold leaves the battlefield before that turn would begin, that opponent takes the extra turn as normal.")
        ruling("2011-09-22", "An “extra turn” means a turn created by a spell or ability. It doesn’t refer to a turn taken in a sanctioned tournament after the time limit for the round has expired.")
        ruling("2011-09-22", "If an effect says “Search your library . . . then shuffle your library,” your opponents shuffle their libraries even though they can’t search.")
        ruling("2011-09-22", "If an effect says “You may search your library . . . If you do, shuffle your library” or “You may search your library . . . then shuffle your library,” your opponents can’t choose to search, so they won’t shuffle.")
    }
}
