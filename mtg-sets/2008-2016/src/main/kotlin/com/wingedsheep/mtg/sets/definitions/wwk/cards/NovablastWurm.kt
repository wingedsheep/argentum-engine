package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

/**
 * Novablast Wurm
 * {3}{G}{G}{W}{W}
 * Creature — Wurm
 * 7/7
 * Whenever this creature attacks, destroy all other creatures.
 */
val NovablastWurm = card("Novablast Wurm") {
    manaCost = "{3}{G}{G}{W}{W}"
    colorIdentity = "GW"
    typeLine = "Creature — Wurm"
    power = 7
    toughness = 7
    oracleText = "Whenever this creature attacks, destroy all other creatures."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.DestroyAll(GameObjectFilter.Creature.notSourceItself())
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "119"
        artist = "Michael Komarck"
        flavorText = "\"The sun was born within its coils, but it fled to the sky. The wurm hungers for its child, and the world will bear its loss.\"\n—Screed of the Mul Daya"
        imageUri = "https://cards.scryfall.io/normal/front/6/4/64733f34-2eb4-4df5-8656-57bdb8b3a983.jpg?1783942041"
        ruling("2010-03-01", "Novablast Wurm's ability triggers and resolves during the declare attackers step, before blockers can be declared.")
        ruling("2010-03-01", "Novablast Wurm's ability destroys all players' creatures (except Novablast Wurm), including yours.")
        ruling("2010-03-01", "If two Novablast Wurms attack, they'll destroy each other. This happens before they can deal combat damage.")
    }
}
