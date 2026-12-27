package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersAsCopy
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.events.AttackPredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DacksDuplicate = card("Dack's Duplicate") {
    manaCost = "{2}{U}{R}"
    colorIdentity = "RU"
    typeLine = "Creature — Shapeshifter"
    power = 0
    toughness = 0
    oracleText = "You may have this creature enter as a copy of any creature on the battlefield, except it has haste and dethrone. (Whenever it attacks the player with the most life or tied for most life, put a +1/+1 counter on it.)"

    replacementEffect(
        EntersAsCopy(
            additionalKeywords = listOf(Keyword.HASTE),
            exceptions = CopyExceptions(
                addedTriggeredAbilities = listOf(TriggeredAbility.create(
                    trigger = Triggers.self.attacks(setOf(AttackPredicate.DefenderIsPlayer)),
                    triggerRestriction = Conditions.PlayerHasMostLife(Player.DefendingPlayer),
                    effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
                ))
            )
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "43"
        artist = "Karl Kopinski"
        imageUri = "https://cards.scryfall.io/normal/front/c/5/c5cd963b-08bd-40a3-be1c-01e20aa41424.jpg?1783939372"
        ruling("2014-05-29", "Once dethrone triggers, it doesn't matter what happens to the players' life totals before the ability resolves. You'll put a +1/+1 counter on the creature even if the defending player doesn't have the most life as the ability resolves.")
        ruling("2014-05-29", "Dack's Duplicate copies exactly what was printed on the original creature and nothing more (unless that creature is copying something else or is a token; see below), except it will have haste and dethrone. It doesn't copy whether that creature is tapped or untapped, whether it has any counters on it or Auras attached to it, or any non-copy effects that have changed its power, toughness, types, color, and so on.")
        ruling("2014-05-29", "Haste and dethrone are part of the copiable values of Dack's Duplicate. If another creature enters the battlefield as or becomes a copy of Dack's Duplicate, it will copy whatever Dack's Duplicate is copying and have haste and dethrone.")
        ruling("2014-05-29", "If Dack's Duplicate somehow enters the battlefield at the same time as another creature, Dack's Duplicate can't become a copy of that creature. You may choose only a creature that's already on the battlefield.")
        ruling("2014-05-29", "The +1/+1 counter is put on the creature before blockers are declared.")
        ruling("2014-05-29", "The ability of Dack's Duplicate doesn't target the creature.")
        ruling("2014-05-29", "If the chosen creature is copying something else (for example, if the chosen creature is another Dack's Duplicate), then Dack's Duplicate enters the battlefield as whatever the chosen creature is copying. It will have haste and dethrone.")
        ruling("2014-05-29", "In a Two-Headed Giant game, dethrone will trigger if the creature attacks either player on the team with the most life or tied for the most life.")
        ruling("2014-05-29", "If the chosen creature is a token, Dack's Duplicate copies the original characteristics of that token as stated by the effect that put the token onto the battlefield. Dack's Duplicate is not a token, even when copying one.")
        ruling("2014-05-29", "You can choose to not copy anything. In that case, Dack's Duplicate enters the battlefield as a 0/0 Shapeshifter creature, and will probably die almost immediately, when state-based actions are next performed.")
        ruling("2014-05-29", "Any enters-the-battlefield abilities of the copied creature will trigger when Dack's Duplicate enters the battlefield. Any \"as [this creature] enters the battlefield\" or \"[this creature] enters the battlefield with\" abilities of the chosen creature will also work.")
        ruling("2014-05-29", "If the copied creature has {X} in its mana cost (such as Grenzo, Dungeon Warden), X is considered to be 0.")
        ruling("2023-07-28", "Dethrone doesn't trigger if the creature attacks a planeswalker, even if its controller has the most life. The same is true if the creature attacks a battle, even if its protector has the most life.")
    }
}
