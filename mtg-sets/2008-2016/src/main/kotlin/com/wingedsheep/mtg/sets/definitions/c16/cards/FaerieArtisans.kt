package com.wingedsheep.mtg.sets.definitions.c16.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FaerieArtisans = card("Faerie Artisans") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Faerie Artificer"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "Whenever a nontoken creature an opponent controls enters, create a token that's a copy of that " +
        "creature except it's an artifact in addition to its other types. Then exile all other tokens " +
        "created with this creature."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.nontoken().opponentControls()).enters()
        effect = Effects.Pipeline {
            val older = gather(GameObjectFilter.Any.createdBySource())
            run(Effects.CreateTokenCopyOfTarget(
                target = EffectTarget.TriggeringEntity,
                addCardTypes = setOf("ARTIFACT"),
                stampCreator = true,
            ))
            exile(older)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "8"
        artist = "Tony Foti"
        imageUri = "https://cards.scryfall.io/normal/front/f/f/ff05c503-2536-48f5-a639-480614a2e5f8.jpg?1783937090"
        ruling("2016-11-08", "If the copied permanent has {X} in its mana cost, X is considered to be 0.")
        ruling("2016-11-08", "If the copied permanent is copying something else (for example, if the copied creature is a Clone), then the token enters the battlefield as whatever that permanent copied.")
        ruling("2016-11-08", "The token is an artifact in addition to its other types. This is a copiable value of the token that other effects may copy.")
        ruling("2016-11-08", "If you control multiple Faerie Artisans, each one’s ability only exiles tokens created with the ability of that specific Faerie Artisans.")
        ruling("2016-11-08", "If the permanent copied by the token had any “when [this permanent] enters the battlefield” abilities, then the token also has those abilities and will trigger them when it’s created. Similarly, any “as [this permanent] enters the battlefield” or “[this permanent] enters the battlefield with” abilities that the token has copied will also work.")
        ruling("2016-11-08", "A token creature that’s a copy of a player’s commander isn’t a commander.")
        ruling("2016-11-08", "The token copies exactly what was printed on the original permanent and nothing else (unless that permanent is copying something else; see below). It doesn’t copy whether that permanent is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, or any non-copy effects that have changed its power, toughness, types, color, or so on.")
    }
}
