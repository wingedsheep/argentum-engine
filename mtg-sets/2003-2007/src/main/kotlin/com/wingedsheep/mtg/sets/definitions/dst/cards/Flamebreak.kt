package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Flamebreak = card("Flamebreak") {
    manaCost = "{R}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Flamebreak deals 3 damage to each creature without flying and each player. Creatures dealt damage " +
        "this way can't be regenerated this turn."

    spell {
        effect = Effects.Pipeline {
            val damaged = runStoringCollection { recipients ->
                Effects.ForEachInGroup(
                    GroupFilter.AllCreatures.withoutKeyword(Keyword.FLYING),
                    Effects.DealDamage(3, EffectTarget.IterationEntity, storeDamagedAs = recipients)
                ) then Effects.DealDamage(3, EffectTarget.PlayerRef(Player.Each), storeDamagedAs = recipients)
            }
            val creatures = filter(damaged, GameObjectFilter.Creature)
            run(Effects.ForEachInCollection(creatures, Effects.CantBeRegenerated(EffectTarget.IterationEntity)))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "61"
        artist = "Trevor Hairsine"
        flavorText = "\"Now I'm thirsty.\"\n—Korva, Vulshok battlemaster"
        imageUri = "https://cards.scryfall.io/normal/front/8/7/87e1f06f-7c87-4da8-b339-e571e391cab1.jpg?1783944439"
    }
}
