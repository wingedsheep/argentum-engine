package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BloodForTheBloodGod = card("Blood for the Blood God!") {
    manaCost = "{8}{B}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Instant"
    oracleText = "This spell costs {1} less to cast for each creature that died this turn.\n" +
        "Discard your hand, then draw eight cards. Blood for the Blood God! deals 8 damage to each " +
        "opponent. Exile Blood for the Blood God!"

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.SelfCast,
            modification = CostModification.ReduceGenericBy(CostReductionSource.Dynamic(DynamicAmounts.creaturesDiedThisTurn(Player.Each)))
        )
    }

    spell {
        selfExile()
        effect = Patterns.Hand.discardHand() then Effects.DrawCards(8) then
            Effects.DealDamage(8, EffectTarget.PlayerRef(Player.EachOpponent))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "108★"
        artist = "Artur Nakhodkin"
        flavorText = "Skulls for the Skull Throne."
        imageUri = "https://cards.scryfall.io/normal/front/3/b/3bdcc637-8f96-40a5-b815-f90bcc38d908.jpg?1783920862"
        ruling("2022-10-07", "The ability that reduces the mana cost only reduces its generic mana cost. It will cost at least {B}{B}{R}, even if more than eight creatures have died this turn.")
    }
}
