package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FleshReaver = card("Flesh Reaver") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Phyrexian Horror"
    power = 4
    toughness = 4
    oracleText = "Whenever this creature deals damage to a creature or opponent, this creature deals that much " +
        "damage to you."

    triggeredAbility {
        trigger = Triggers.or(
            Triggers.self.dealsDamage(Recipient.AnyCreature),
            Triggers.self.dealsDamage(Recipient.Opponent)
        )
        effect = Effects.DealDamage(DynamicAmounts.triggerDamageAmount(), EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "136"
        artist = "Pete Venters"
        flavorText = "Though the reaver is horrifyingly effective, its dorsal vents spit a highly corrosive cloud of filth."
        imageUri = "https://cards.scryfall.io/normal/front/e/3/e3dc6a91-ca13-45da-ba65-8fbb16c159c0.jpg?1783946344"
        ruling("2022-12-08", "Flesh Reaver’s ability triggers whenever it deals any damage to a creature or opponent, not only combat damage.")
    }
}
