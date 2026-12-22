package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val LightningCloud = card("Lightning Cloud") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Whenever a player casts a red spell, you may pay {R}. If you do, this enchantment deals 1 damage " +
        "to any target."

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts(GameObjectFilter.Any.withColor(Color.RED))
        val recipient = target(Targets.Any)
        effect = Effects.MayPay(ManaCost.parse("{R}"), Effects.DealDamage(1, recipient))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "87"
        artist = "John Matson"
        flavorText = "The mightiest clouds sit upon spires of fire.\n—Femeref adage"
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7fcfc2ad-a1a4-4f65-a239-f11383aaafe1.jpg?1783946988"
        ruling("2004-10-04", "Triggers when the spell is cast.")
        ruling("2004-10-04", "You pick the target when putting the triggered ability on the stack, but you don’t choose whether or not to pay {R} until the triggered ability resolves.")
    }
}
