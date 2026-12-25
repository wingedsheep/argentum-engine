package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ShadowInTheWarp = card("Shadow in the Warp") {
    manaCost = "{1}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Enchantment"
    oracleText = "The first creature spell you cast each turn costs {2} less to cast.\n" +
        "Whenever an opponent casts their first noncreature spell each turn, this enchantment deals 2 " +
        "damage to that player."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.YouCast(GameObjectFilter.Creature),
            modification = CostModification.ReduceGeneric(2)
        )
        condition = Conditions.Not(Conditions.YouCastSpellsThisTurn(1, GameObjectFilter.Creature))
    }

    triggeredAbility {
        trigger = Triggers.anOpponent.castsNth(1, GameObjectFilter.Noncreature)
        effect = Effects.DealDamage(2, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "140"
        artist = "Kim Sokol"
        flavorText = "The astropath collapsed, his empty eye sockets aglow. He spoke three words before falling lifeless to the ground: \"They . . . are . . . coming!\""
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bd60cd99-1511-4903-b678-ff5a1853a742.jpg?1783920836"
        ruling("2022-10-07", "Both the first and last abilities of Shadow in the Warp take into account spells cast before it was on the battlefield. For example, if an opponent cast a noncreature spell before it was on the battlefield, then casts a noncreature spell after it is put on the battlefield, Shadow in the Warp's second ability won't trigger because that is the second noncreature spell they've cast that turn.")
    }
}
