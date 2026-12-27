package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MyCrushingMasterstroke = card("My Crushing Masterstroke") {
    colorIdentity = ""
    typeLine = "Scheme"
    oracleText = "When you set this scheme in motion, gain control of all nonland permanents your opponents control until end of turn. Untap those permanents. They gain haste until end of turn. Each of them attacks its owner this turn if able."

    triggeredAbility {
        trigger = VariantTriggers.setInMotion()
        val permanent = EffectTarget.IterationEntity
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.NonlandPermanent.opponentControls()),
            Effects.GainControl(permanent, Duration.EndOfTurn) then
                Effects.Untap(permanent) then
                Effects.GrantKeyword(Keyword.HASTE, permanent) then
                Effects.MarkMustAttackThisTurn(permanent, EffectTarget.PlayerRef(Player.OwnerOfIterationEntity))
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "342"
        artist = "Jana Heidersdorf"
        imageUri = "https://cards.scryfall.io/normal/front/3/6/3623d4e2-fe39-4a41-b04e-e972431df5d4.jpg?1783909546"
        ruling("2024-09-20", "Each of those permanents that is a creature at the time your declare attackers step begins must attack its owner if able. This includes permanents that became creatures after you gained control of them. Any of those permanents that aren't creatures at that time can't attack.")
        ruling("2024-09-20", "Each of those permanents attacks its owner if able, not necessarily the player you gained control of it from.")
        ruling("2024-09-20", "If, during your declare attackers step, one of the permanents you gained control of this way that's a creature is tapped or is affected by a spell or ability that says it can't attack, then it doesn't attack. If there's a cost associated with having that creature attack, you aren't forced to pay that cost, so it doesn't have to attack in that case either.")
        ruling("2024-09-20", "If one of those creatures can't attack its owner that turn due to a spell or ability (such as Chronomantic Escape), you may have it attack another player, attack a planeswalker an opponent controls, attack a battle an opponent protects, or not attack at all. If there's a cost with having that creature attack its owner, you aren't forced to pay that cost, so you may have it attack another player, attack a planeswalker an opponent controls, attack a battle an opponent protects, or not attack at all.")
    }
}
