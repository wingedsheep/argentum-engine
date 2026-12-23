package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val TombstoneStairwell = card("Tombstone Stairwell") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "World Enchantment"
    oracleText = "Cumulative upkeep {1}{B} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "At the beginning of each upkeep, if this enchantment is on the battlefield, each player creates a " +
        "2/2 black Zombie creature token with haste named Tombspawn for each creature card in their " +
        "graveyard.\n" +
        "At the beginning of each end step and when this enchantment leaves the battlefield, destroy all " +
        "tokens created with this enchantment. They can't be regenerated."

    cumulativeUpkeep(ManaCost.parse("{1}{B}"))

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.SourceInZone(Zone.BATTLEFIELD)
        effect = Effects.ForEachPlayer(
            Player.Each,
            Effects.CreateToken(
                count = DynamicAmounts.creatureCardsInYourGraveyard(),
                power = 2, toughness = 2,
                colors = setOf(Color.BLACK),
                creatureTypes = setOf("Zombie"),
                keywords = setOf(Keyword.HASTE),
                name = "Tombspawn",
                stampCreator = true
            )
        )
    }

    val destroyTokens = Effects.DestroyAll(GameObjectFilter.Permanent.createdBySource(), noRegenerate = true)

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        effect = destroyTokens
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = destroyTokens
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "149"
        artist = "Dom!"
        imageUri = "https://cards.scryfall.io/normal/front/f/8/f8fe2f99-7ec2-490c-8ec3-aa2fb4680826.jpg?1783947085"
        ruling("2008-10-01", "This has the supertype world. When a world permanent enters, any world permanents that were already on the battlefield are put into their owners' graveyards. This is a state-based action called the \"world rule.\" The new world permanent stays on the battlefield. If two world permanents enter at the same time, they're both put into their owners' graveyards.")
        ruling("2004-10-04", "All the tokens are put onto the battlefield simultaneously.")
        ruling("2004-10-04", "Both the cumulative upkeep and the triggered ability trigger at the beginning of upkeep, so you can choose what order they resolve.")
        ruling("2004-10-04", "You control the triggered ability, but each player controls the token creature they put onto the battlefield due to the ability's effect.")
        ruling("2004-10-04", "Does not put the Zombies onto the battlefield if this card is not still on the battlefield when its ability resolves.")
        ruling("2004-10-04", "If something changes the names of the tokens, then the \"at end of turn\" ability will still destroy them.")
    }
}
