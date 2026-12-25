package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FirbolgFlutist = card("Firbolg Flutist") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Giant Bard"
    power = 4
    toughness = 4
    oracleText = "Enthralling Performance — When this creature enters, gain control of target creature you don't " +
        "control until end of turn. Untap it. It gains haste and myriad until end of turn. (Whenever it " +
        "attacks, for each opponent other than defending player, you may create a token copy that's tapped " +
        "and attacking that player or a planeswalker they control. Exile the tokens at end of combat.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.GainControl(t, Duration.EndOfTurn) then Effects.Untap(t) then Effects.GrantKeyword(Keyword.HASTE, t) then Effects.GrantKeyword(Keyword.MYRIAD, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "174"
        artist = "Joseph Weston"
        imageUri = "https://cards.scryfall.io/normal/front/7/3/73255900-11ac-4a82-bd30-2dc24addd8e6.jpg?1783922740"
        ruling("2022-06-10", "Firbolg Flutist's triggered ability can target any creature you don't control, even one that is untapped.")
        ruling("2022-06-10", "Gaining control of a creature doesn't cause you to gain control of any Auras or Equipment attached to it.")
        ruling("2022-06-10", "Each token copies exactly what was printed on the original creature and nothing else. It doesn’t copy whether that creature is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, or any non-copy effects that have changed its power, toughness, types, color, and so on.")
        ruling("2022-06-10", "If myriad creates more than one token for any given player (due to an effect such as the one Doubling Season creates), you may choose separately for each token whether it’s attacking the player or a planeswalker they control.")
        ruling("2022-06-10", "Any enters-the-battlefield abilities of the copied creature will trigger when the tokens enter the battlefield. Any “as [this permanent] enters the battlefield” or “[this permanent] enters the battlefield with” abilities of the copied creature will also work.")
        ruling("2022-06-10", "The term “defending player” in the myriad rules (or any other ability of an attacking creature) refers to the player the creature with myriad was attacking or the controller of the planeswalker it was attacking at the time the ability resolves. If that creature is no longer attacking, it refers to the player it was last attacking or the controller of the planeswalker it was last attacking.")
        ruling("2022-06-10", "Although the tokens enter the battlefield attacking, they were never declared as attackers. Abilities that trigger whenever a creature attacks won’t trigger, including the myriad ability of the tokens. If there are any costs to have a creature attack, those costs won’t apply to the tokens.")
        ruling("2022-06-10", "The tokens all enter the battlefield at the same time.")
        ruling("2022-06-10", "If the defending player is your only opponent, no tokens are put onto the battlefield.")
        ruling("2022-06-10", "You choose whether each token is attacking the player or a planeswalker they control as the token is created. If it’s attacking a planeswalker, you choose which one.")
    }
}
