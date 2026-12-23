package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val RadiantPerformer = card("Radiant Performer") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Wizard"
    power = 2
    toughness = 2
    oracleText = "Flash\n" +
        "When this creature enters, if you cast it from your hand, choose target spell or ability that " +
        "targets only a single permanent or player. Copy that spell or ability for each other permanent or " +
        "player the spell or ability could target. Each copy targets a different one of those permanents " +
        "and players."

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.YouCastIt(Zone.HAND)
        val t = target(TargetFilter.SpellOrAbilityOnStack.targetsOnly(GameObjectFilter.Permanent, includePlayers = true))
        effect = Effects.CopyForEachOtherPossibleTarget(
            candidates = GameObjectFilter.Permanent,
            target = t,
            includePlayers = true,
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "54"
        artist = "Alessandra Pisano"
        imageUri = "https://cards.scryfall.io/normal/front/e/8/e8faedf4-1178-4f5d-8f46-7277dfe1ae2c.jpg?1783927591"
        ruling("2021-04-16", "You copy the spell or ability for every permanent or player it could target. That is, you don't choose either permanents or players and then make copies based on that.")
        ruling("2021-04-16", "You control all the copies, and you'll choose which copy targets which permanent or player. For example, if the original spell says, \"Destroy target creature,\" you'll ultimately choose the order in which each creature targeted by a copy is destroyed. Remember that the original spell or ability will resolve after all of the copies.")
        ruling("2021-04-16", "Each copy you create will cause your magecraft abilities to trigger.")
        ruling("2021-04-16", "You can choose a spell or ability with multiple targets as long as all of those targets are the same permanent or player.")
    }
}
