package com.wingedsheep.mtg.sets.definitions.clu.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.AttackPredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val UndercoverButler = card("Undercover Butler") {
    manaCost = "{2}{U/B}"
    colorIdentity = "BU"
    typeLine = "Creature — Human Rogue"
    power = 2
    toughness = 3
    oracleText = "Whenever this creature attacks the player with the most life or tied for most life, it can't be blocked this turn."

    triggeredAbility {
        trigger = Triggers.self.attacks(setOf(AttackPredicate.DefenderIsPlayer))
        triggerRestriction = Conditions.PlayerHasMostLife(Player.DefendingPlayer)
        effect = Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "49"
        artist = "Kim Sokol"
        flavorText = "Dress for the job you want them to think you have."
        imageUri = "https://cards.scryfall.io/normal/front/d/0/d0b24567-8fb7-4ec0-b81b-21a141c3861a.jpg?1783912570"
        ruling("2024-02-02", "Once Undercover Butler's ability triggers, it doesn't matter what happens to players' life totals before the ability resolves. Undercover Butler won't be able to be blocked this turn even if the defending player doesn't have the most life and isn't tied for most life as the ability resolves.")
        ruling("2024-02-02", "Undercover Butler's ability doesn't trigger if it attacks a planeswalker or battle, no matter what the life total of the planeswalker's controller or battle's protector is.")
    }
}
