package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LimDulsHex = card("Lim-Dûl's Hex") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, for each player, this enchantment deals 1 damage to that player " +
        "unless they pay {B} or {3}."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.ForEachPlayer(
            Player.ActivePlayerFirst,
            Effects.PayOrSuffer(
                cost = Costs.pay.Choice(listOf(Costs.pay.Mana("{B}"), Costs.pay.Mana("{3}"))),
                suffer = Effects.DealDamage(1, EffectTarget.Controller)
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "146"
        artist = "Liz Danforth"
        flavorText = "\"The weak shall fall. The strong shall remain.\"\n—Lim-Dûl, the Necromancer"
        imageUri = "https://cards.scryfall.io/normal/front/a/f/af976f42-3d56-4e32-8294-970a276a4bf3.jpg?1783947498"
    }
}
