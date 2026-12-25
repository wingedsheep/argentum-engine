package com.wingedsheep.mtg.sets.definitions.mic.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GhoulsNightOut = card("Ghouls' Night Out") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "For each player, choose a creature card in that player's graveyard. Put those cards onto the " +
        "battlefield under your control. They're black Zombies in addition to their other colors and types " +
        "and they gain decayed. (A creature with decayed can't block. When it attacks, sacrifice it at end " +
        "of combat.)"

    spell {
        effect = Effects.Pipeline {
            val chosen = collectFrom(Player.Each) {
                val cards = gather(Zone.GRAVEYARD, Player.You, GameObjectFilter.Creature)
                chooseExactly(1, cards, chooser = Chooser.SourceController, prompt = "Choose a creature card to return")
            }
            val returned = moveTracked(
                chosen,
                CardDestination.ToZone(Zone.BATTLEFIELD, Player.You),
                entersWith = EntersWithCharacteristics(
                    addedColors = setOf(Color.BLACK),
                    addedSubtypes = setOf(Subtype.ZOMBIE)
                )
            )
            run(Effects.ForEachInCollection(returned, Effects.GrantKeyword(Keyword.DECAYED, EffectTarget.IterationEntity, Duration.Permanent)))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "19"
        artist = "Fajareka Setiawan"
        imageUri = "https://cards.scryfall.io/normal/front/f/5/f532dce5-66b7-4f42-87c3-c7cb8d47d10e.jpg?1783925378"
        ruling("2021-09-24", "If any creature cards put onto the battlefield this way become permanents that aren't creatures because of another effect, those permanents won't be Zombies, but they will gain decayed.")
        ruling("2021-09-24", " Decayed does not create any attacking requirements. You may choose not to attack with a creature that has decayed.")
        ruling("2021-09-24", " Decayed does not grant haste. Creatures with decayed that enter the battlefield during your turn may not attack until your next turn.")
        ruling("2021-09-24", " Decayed represents a static ability and a triggered ability. \"Decayed\" means \"This creature can't block\" and \"When this creature attacks, sacrifice it at end of combat.\"")
        ruling("2021-09-24", "The creatures will enter the battlefield simultaneously. They will see each other enter for the purposes of triggered abilities.")
        ruling("2021-09-24", " Once a creature with decayed attacks, it will be sacrificed at end of combat, even if it no longer has decayed at that time.")
    }
}
