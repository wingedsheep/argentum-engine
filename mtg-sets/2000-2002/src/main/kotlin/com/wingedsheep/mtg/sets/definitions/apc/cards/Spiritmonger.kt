package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Spiritmonger = card("Spiritmonger") {
    manaCost = "{3}{B}{G}"
    colorIdentity = "BG"
    typeLine = "Creature — Beast"
    power = 6
    toughness = 6
    oracleText = "Whenever this creature deals damage to a creature, put a +1/+1 counter on this creature.\n" +
        "{B}: Regenerate this creature.\n" +
        "{G}: This creature becomes the color of your choice until end of turn."

    triggeredAbility {
        trigger = Triggers.self.dealsDamage(to = Recipient.AnyCreature)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Mana("{B}")
        effect = Effects.Regenerate(EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Mana("{G}")
        effect = Effects.ChooseColorThen(Effects.ChangeColorToChosen(EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "121"
        artist = "Glen Angus"
        imageUri = "https://cards.scryfall.io/normal/front/b/9/b96d6e67-f690-4f19-bb25-a7c2d2aaf42f.jpg?1783945331"
        ruling("2022-12-08", "Activating the regeneration ability creates a replacement effect that acts like a shield, replacing the next time Spiritmonger would be destroyed that turn. This shield works against effects that try to destroy Spiritmonger or lethal damage that would be dealt to Spiritmonger.")
        ruling("2022-12-08", "Spiritmonger can regenerate even if it isn't in combat, it's already tapped, or it's undamaged.")
        ruling("2022-12-08", "You can activate the regeneration ability even if Spiritmonger isn't at risk of being destroyed.")
        ruling("2022-12-08", "Spiritmonger's last ability causes it to become only the chosen color. It will no longer be the colors it was previously.")
    }
}
