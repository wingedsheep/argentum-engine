package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Rhys the Exiled — Morningtide #135
 * {2}{G} · Legendary Creature — Elf Warrior · 3/2
 *
 * Whenever Rhys attacks, you gain 1 life for each Elf you control.
 * {B}, Sacrifice an Elf: Regenerate Rhys.
 *
 * The attack trigger counts Elf permanents you control at resolution (Rhys included); the
 * regeneration cost may sacrifice Rhys itself, which leaves the shield with nothing to protect.
 */
val RhysTheExiled = card("Rhys the Exiled") {
    manaCost = "{2}{G}"
    colorIdentity = "BG"
    typeLine = "Legendary Creature — Elf Warrior"
    power = 3
    toughness = 2
    oracleText = "Whenever Rhys attacks, you gain 1 life for each Elf you control.\n" +
        "{B}, Sacrifice an Elf: Regenerate Rhys."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.GainLife(
            DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.withSubtype(Subtype.ELF)).count()
        )
    }

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{B}"),
            Costs.Sacrifice(GameObjectFilter.Permanent.withSubtype(Subtype.ELF)),
        )
        effect = Effects.Regenerate(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "135"
        artist = "Steve Prescott"
        flavorText = "Once a famed hunter and packmaster, now a renegade seeking his own path."
        imageUri = "https://cards.scryfall.io/normal/front/f/2/f26da029-9c95-4e9b-9a1b-62048c16acaf.jpg?1783942776"
        ruling(
            "2008-04-01",
            "You may sacrifice Rhys the Exiled to pay for its own regeneration ability. However, " +
                "since Rhys is no longer on the battlefield, the ability will have no effect."
        )
    }
}
