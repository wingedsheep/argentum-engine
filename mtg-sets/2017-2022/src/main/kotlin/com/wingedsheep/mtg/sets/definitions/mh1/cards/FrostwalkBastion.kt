package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FrostwalkBastion = card("Frostwalk Bastion") {
    colorIdentity = ""
    typeLine = "Snow Land"
    oracleText = "{T}: Add {C}.\n" +
        "{1}{S}: Until end of turn, this land becomes a 2/3 Construct artifact creature. It's still a land. ({S} can be paid with one mana from a snow source.)\n" +
        "Whenever this land deals combat damage to a creature, tap that creature and it doesn't untap during its controller's next untap step."

    activatedAbility {
        cost = Costs.Tap
        manaAbility = true
        effect = Effects.AddColorlessMana(1)
    }

    activatedAbility {
        cost = Costs.Mana("{1}{S}")
        effect = Effects.BecomeCreature(
            power = 2, toughness = 3, creatureTypes = setOf("Construct"), addTypes = setOf("ARTIFACT")
        )
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyCreature)
        val t = EffectTarget.DamageRecipient
        effect = Effects.Tap(t) then
            Effects.GrantKeyword(AbilityFlag.DOESNT_UNTAP, t, Duration.UntilAfterAffectedControllersNextUntap())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "240"
        artist = "Jedd Chevrier"
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bfb5d83f-2b7c-4c22-ac37-938e7cd1654a.jpg?1783933067"
        ruling("2019-06-14", "A creature dealt combat damage by Frostwalk Bastion won't untap during its controller's next untap step, even if it was already tapped and even if Frostwalk Bastion leaves the battlefield before then.")
        ruling("2019-06-14", "If you turn Frostwalk Bastion into a creature but haven't controlled it continuously since your most recent turn began, you won't be able to activate its mana ability or attack with it.")
    }
}
