package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.references.SeatDirection
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BarroomBrawl = card("Barroom Brawl") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Target creature you control fights target creature the opponent to your left controls. Then that " +
        "player may copy this spell and may choose new targets for the copy."

    spell {
        val a = target(TargetFilter.CreatureYouControl)
        val b = target(TargetFilter(GameObjectFilter.Creature.targetPlayerControls(EffectTarget.PlayerRef(Player.Neighbor(SeatDirection.LEFT, opponentsOnly = true)))))
        effect = Effects.Fight(a, b) then Effects.May(Effects.CopyTargetSpell(EffectTarget.Self, copier = Player.Neighbor(SeatDirection.LEFT, opponentsOnly = true)), decisionMaker = EffectTarget.PlayerRef(Player.Neighbor(SeatDirection.LEFT, opponentsOnly = true)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "217"
        artist = "Craig J Spearing"
        flavorText = "\"I'll see your three dragons and raise you two fists!\""
        imageUri = "https://cards.scryfall.io/normal/front/0/4/0452a08e-1a04-432f-9c35-11699d7d44fe.jpg?1783922720"
        ruling("2022-06-10", "Each copy of Barroom Brawl also includes the opportunity to create a copy, so as long as there are legal targets available and the copies keep successfully resolving, the brawl can continue.")
        ruling("2022-06-10", "If the opponent to your left chooses to copy Barroom Brawl but not change its targets, both targets will probably be illegal as the copy tries to resolve (at a minimum, both targets would have to survive and switch controllers in response to still be legal targets for the copy), and the player to their left will not be able to copy it.")
        ruling("2022-06-10", "If both targets are illegal as Barroom Brawl attempts to resolve, it does nothing. No copy will be created.")
        ruling("2022-06-10", "In a two-player game, the other player is the opponent to your left.")
        ruling("2022-06-10", "The opponent to your left may choose the creature they control that was part of the original fight as the first target for their copy, even if it would die after the original spell is done resolving. If it does die, however, it will be an illegal target as the copy tries to resolve.")
        ruling("2022-06-10", "If one target is legal and the other is not legal as Barroom Brawl resolves, neither creature will deal damage. However, the opponent to your left may still choose to copy Barroom Brawl.")
    }
}
