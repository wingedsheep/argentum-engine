package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Barishi = card("Barishi") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Elemental"
    power = 4
    toughness = 3
    oracleText = "When this creature dies, exile it, then shuffle all creature cards from your graveyard into your " +
        "library."

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.Exile(EffectTarget.Self, fromZone = Zone.GRAVEYARD) then Effects.Pipeline {
            val creatures = gather(Zone.GRAVEYARD, filter = GameObjectFilter.Creature)
            move(creatures, CardDestination.ToZone(Zone.LIBRARY))
            run(Effects.ShuffleLibrary())
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "119"
        artist = "Ted Naifeh"
        imageUri = "https://cards.scryfall.io/normal/front/f/2/f263eb80-f8f2-4b32-8e8b-a297de9f3666.jpg?1783946722"
        ruling("2008-04-01", "The player who controlled Barishi when it left the battlefield is the player who controls the ability. It doesn't matter whose graveyard Barishi is put into.")
        ruling("2008-04-01", "If Barishi isn't in your graveyard by the time the ability resolves, you still shuffle all creature cards from your graveyard into your library.")
    }
}
