package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val UrsineMonstrosity = card("Ursine Monstrosity") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Bear Mutant"
    power = 3
    toughness = 3
    oracleText = "Trample\n" +
        "At the beginning of combat on your turn, mill a card and choose an opponent at random. This " +
        "creature attacks that player this combat if able. Until end of turn, this creature gains " +
        "indestructible and gets +1/+1 for each card type among cards in your graveyard."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        val size = DynamicAmounts.zone(Player.You, Zone.GRAVEYARD).distinctTypes()
        effect = Patterns.Library.mill(1) then
            Effects.ChooseOpponent(random = true) then
            Effects.MarkMustAttackThisCombat(EffectTarget.Self, EffectTarget.PlayerRef(Player.ChosenOpponent)) then
            Effects.GrantKeyword(Keyword.INDESTRUCTIBLE, EffectTarget.Self) then
            Effects.ModifyStats(size, size, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "36"
        artist = "Carlos Palma Cruchaga"
        imageUri = "https://cards.scryfall.io/normal/front/7/3/73cc6df4-3564-4ace-bf8a-eac3e62d725a.jpg?1783909653"
        ruling("2024-09-20", "If Ursine Monstrosity isn't forced to attack the chosen player for one of the above reasons but can still attack, you may choose to have it attack another player, a planeswalker, a battle, or nothing at all.")
        ruling("2024-09-20", "If you can't mill a card, you'll still follow the rest of the instructions of Ursine Monstrosity's last ability.")
        ruling("2024-09-20", "Ursine Monstrosity must attack the chosen player if able, not a planeswalker they control or a battle they protect.")
        ruling("2024-09-20", "The card types in Magic include artifact, battle, creature, enchantment, instant, kindred, land, planeswalker, and sorcery. Legendary, basic, and snow are supertypes, not card types; Horror and Room are subtypes, not card types.")
        ruling("2024-09-20", "If, during your declare attackers step, Ursine Monstrosity is tapped, is affected by a spell or ability that says it can't attack, or hasn't been under your control continuously since your turn began (and doesn't have haste), then it doesn't attack. If there's a cost associated with having Ursine Monstrosity attack the chosen player, you aren't forced to pay that cost, so it doesn't have to attack that player in that case either.")
        ruling("2024-09-20", "If your turn has multiple combat phases, Ursine Monstrosity's last ability triggers at the beginning of each of them. Ignore any choices made for its last ability during previous combat phases.")
    }
}
