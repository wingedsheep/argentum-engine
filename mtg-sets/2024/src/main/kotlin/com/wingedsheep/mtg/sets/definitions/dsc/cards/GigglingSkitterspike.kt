package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GigglingSkitterspike = card("Giggling Skitterspike") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Toy"
    power = 1
    toughness = 1
    oracleText = "Indestructible\n" +
        "Whenever this creature attacks, blocks, or becomes the target of a spell, it deals damage equal " +
        "to its power to each opponent.\n" +
        "{5}: Monstrosity 5. (If this creature isn't monstrous, put five +1/+1 counters on it and it " +
        "becomes monstrous.)"

    keywords(Keyword.INDESTRUCTIBLE)

    triggeredAbility {
        trigger = Triggers.or(
            Triggers.self.attacks(), Triggers.self.blocks(),
            Triggers.self.becomesTarget(spellsOnly = true)
        )
        effect = Effects.DealDamage(DynamicAmounts.sourcePower(), EffectTarget.PlayerRef(Player.EachOpponent))
    }

    activatedAbility {
        cost = Costs.Mana("{5}")
        effect = Effects.Monstrosity(5)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "39"
        artist = "Nino Is"
        imageUri = "https://cards.scryfall.io/normal/front/f/b/fba20e7e-9581-4a9b-bdda-5c85d3450d4c.jpg?1783909652"
        ruling("2024-09-20", "If Giggling Skitterspike is no longer on the battlefield when its second ability resolves, use its power as it last existed on the battlefield to determine how much damage it deals.")
        ruling("2024-09-20", "Monstrous isn't an ability that a creature has. It's just something true about that creature. If the creature stops being a creature or loses its abilities, it will continue to be monstrous.")
        ruling("2024-09-20", "Once a creature becomes monstrous, it can't become monstrous again. If the creature is already monstrous when the monstrosity ability resolves, nothing happens.")
    }
}
