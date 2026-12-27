package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SoulsOfTheFaultless = card("Souls of the Faultless") {
    manaCost = "{W}{B}{B}"
    colorIdentity = "WB"
    typeLine = "Creature — Spirit"
    power = 0
    toughness = 4
    oracleText = "Defender (This creature can't attack.)\n" +
        "Whenever this creature is dealt combat damage, you gain that much life and attacking player loses that much life."

    keywords(Keyword.DEFENDER)

    triggeredAbility {
        trigger = Triggers.self.isDealtDamage(damageType = DamageType.Combat)
        val damage = DynamicAmounts.triggerDamageAmount()
        effect = Effects.Pipeline {
            run(Effects.GainLife(damage))
            // In shared team turns either attacking player can lose the life.
            val attacking = filter(Player.Each, Conditions.IsYourTurn)
            val player = chooseExactly(1, attacking, prompt = "Choose an attacking player", useTargetingUI = true)
            run(Effects.LoseLife(damage, EffectTarget.PlayerRef(player.asPlayers)))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "131"
        artist = "Pat Lee"
        flavorText = "\"More horrible than their empty forms are their noble eyes. I dare not strike.\"\n—Klattic, Boros legionnaire"
        imageUri = "https://cards.scryfall.io/normal/front/2/4/24f02a09-e959-438c-ab48-abd34b10d07c.jpg"
        ruling("2006-02-01", "If Souls of the Faultless is dealt combat damage in a Two-Headed Giant game, you may choose either member of the attacking team as the player who will lose life. The player you choose doesn't have to be the controller of a creature that dealt damage to Souls of the Faultless.")
        ruling("2006-02-01", "If Souls of the Faultless somehow attacks and is dealt combat damage, you will both gain and lose life when its ability resolves.")
    }
}
